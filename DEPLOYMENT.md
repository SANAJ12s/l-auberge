# Deploying L'Auberge

L'Auberge runs as a public demo on free hosting:

```
Browser ──► Vercel (static Vue + Kaplay build of web/)
              ├─ /api/inn/*        ──proxy + X-Origin-Secret──► Render: l-auberge-inn       (Docker, free)
              └─ /api/consulate/*  ──proxy + X-Origin-Secret──► Render: l-auberge-consulate (Docker, free)
                                                                 inn ──HTTPS + X-Origin-Secret──► consulate
```

- The browser only talks to the Vercel domain. The frontend keeps its relative `/api/inn` and `/api/consulate` URLs,
  exactly as with the Vite proxy in development, so there is no CORS to configure.
- Vercel adds a shared secret header to every proxied request. The Java services refuse any request without it
  (except `/heartbeat`), so they cannot be written to directly, bypassing the proxy.
- Persistence is in memory: the demo is **shared** (all visitors play in the same inn) and **ephemeral** (it resets
  whenever a service sleeps, restarts or redeploys). Visitors are told so on the landing page and the waking screen.

Expected cost: **$0/month** (Render Free + Vercel Hobby).

## Platform facts this setup relies on

Checked in the official documentation (December 2026):

| Fact | Source |
|---|---|
| Free web service: 0.1 CPU, 512 MB RAM, Docker runtime supported. | render.com/docs/web-services, /docs/blueprint-spec |
| 750 free instance hours per **workspace** per month; sleeping services consume none. Exhausted → all free services suspended until next month. | render.com/docs/free |
| Spins down after 15 min without inbound traffic; spinning up takes about one minute; requests wait meanwhile. Ephemeral filesystem. | render.com/docs/free |
| Free services can *send* but cannot *receive* private-network traffic → the inn calls the consulate over its public HTTPS URL. | render.com/docs/free, /docs/private-network |
| Environment variables of a Docker service are passed to `docker build` as build arguments → `APP` selects the module. | render.com/docs/docker |
| Services must bind `0.0.0.0` on `PORT` (default `10000`). | render.com/docs/web-services |
| External rewrites/routes proxy requests; proxied request timeout is **120 s** on every plan (`ROUTER_EXTERNAL_TARGET_ERROR`). | vercel.com/docs/routing/rewrites, /docs/limits |
| `routes` may use `$VAR` in `dest` and set request headers from env vars at request time (`transforms`). | vercel.com/docs/project-configuration/vercel-json |
| Projects created after 2026-04-06 cache external rewrite responses according to upstream `Cache-Control`. The services send `Cache-Control: no-store`, and `vercel.json` also disables rewrite caching for `/api/*`. | vercel.com/docs/routing/rewrites |
| Vercel overwrites `X-Forwarded-For` with the visitor's IP (anti-spoofing) → used as the rate-limit key. | vercel.com/docs/headers/request-headers |
| Hobby: 100 GB fast data transfer/month; a Hobby project cannot be connected to a repository owned by a GitHub *organization*. | vercel.com/docs/plans/hobby |

Measured locally under Render-like limits (`--cpus 0.1 --memory 512m`): each service starts in about 25–30 s and uses
about 90 MB of RAM.

## 1. Render: the two Java services

Prerequisites: a Render account linked to the GitHub account that owns the repository.

1. Render dashboard → **New** → **Blueprint** → choose the repository and the branch **`deployment/web`**.
2. Render reads [`render.yaml`](render.yaml) and proposes two **Free** web services, `l-auberge-consulate` and
   `l-auberge-inn`. Confirm that both show the *Free* plan, then **Apply**.
3. Wait for both deploys to finish (the first Maven build takes a few minutes).
4. Note each service's URL on its page. If they are not exactly `https://l-auberge-consulate.onrender.com` and
   `https://l-auberge-inn.onrender.com` (the names were taken), edit `-Dconsulate.url=` in the inn's `JAVA_OPTS`
   (dashboard → l-auberge-inn → Environment, or in `render.yaml`) and redeploy the inn.
5. Copy the generated secret: l-auberge-consulate → **Environment** → `ORIGIN_SECRET` → reveal. The inn receives the
   same value automatically (`fromService` in `render.yaml`).
6. Check:
   ```sh
   curl -s "https://l-auberge-inn.onrender.com/heartbeat?token=check"        # {"token":"check",...}
   curl -s -o /dev/null -w '%{http_code}\n' https://l-auberge-inn.onrender.com/inn   # 403: secret required
   ```

## 2. Vercel: the frontend

Prerequisites: a Vercel account (Hobby) linked to the same GitHub account.

1. Vercel dashboard → **Add New… → Project** → import the repository.
2. **Root Directory**: `web`. Framework preset: **Vite** (also set in [`web/vercel.json`](web/vercel.json), with
   `npm ci`, `npm run build` and the `dist` output).
3. **Environment Variables** (tick *Production* and *Preview*):

   | Name | Value |
   |---|---|
   | `INN_API_URL` | `https://l-auberge-inn.onrender.com` (no trailing slash) |
   | `CONSULATE_API_URL` | `https://l-auberge-consulate.onrender.com` (no trailing slash) |
   | `ORIGIN_SECRET` | the value copied from Render, mark it *Sensitive* |

4. **Deploy**. Vercel's production branch defaults to `main`: either deploy `deployment/web` as a preview first, or
   set Settings → Git → **Production Branch** to `deployment/web`.
5. Check, replacing the domain with yours:
   ```sh
   D=https://<project>.vercel.app
   curl -s "$D/api/inn/heartbeat?token=check"          # {"token":"check",...}  (also proves query strings pass)
   curl -s "$D/api/consulate/heartbeat?token=check"
   curl -sI "$D/api/inn/inn" | grep -i cache-control  # no-store
   ```
   Then open the site: the waking screen may show for up to a minute, then the landing page appears. Enter the inn,
   run a night, enter the consulate: the night appears as received.

If a check returns a literal `${INN_API_URL}` error or 403, an environment variable is missing or the secret differs:
fix it in Vercel and **redeploy** (variables are bound to a deployment).

## Configuration reference

All safeguards are **off unless their variable is set**, so local runs and tests behave as before.

| Variable (Java services) | Render value | Effect |
|---|---|---|
| `PORT` | set by Render (10000) | Port to bind; defaults to 9091 (inn) / 9092 (consulate). |
| `JAVA_OPTS` | see `render.yaml` | `-Dpersistence=memory`, `-Dconsulate.url=…` (inn), JVM limits for 512 MB. |
| `ORIGIN_SECRET` | generated | Requests without `X-Origin-Secret: <value>` get 403, except `/heartbeat`. The inn sends it to the consulate. |
| `RATE_LIMIT_READS_PER_MINUTE` | 600 | Per visitor IP (`X-Forwarded-For`), GET/HEAD/OPTIONS; over → 429 + `Retry-After`. |
| `RATE_LIMIT_WRITES_PER_MINUTE` | 120 | Same for POST/PUT/DELETE. |
| `MAX_REQUEST_BODY_BYTES` | 65536 | Larger bodies get 413, with or without `Content-Length`. |

| Variable (Vercel) | Effect |
|---|---|
| `INN_API_URL`, `CONSULATE_API_URL` | Proxy destinations of `/api/inn/*` and `/api/consulate/*`. |
| `ORIGIN_SECRET` | Sent as `X-Origin-Secret` on every proxied request. |

Every API response carries `Cache-Control: no-store`.

## Running locally

Unchanged: `docker compose up --build`, then http://localhost:9090. To run as in production (secret, limits, Render
port), set the same variables on the services and `ORIGIN_SECRET` on the `frontend` service: the Vite preview proxy
then adds the header like Vercel does.

## Operations

- **Waking up.** The frontend asks both heartbeats until they answer (20 s per attempt, retry every 3 s, gives up after
  3 min with *Try again* / *Enter anyway*). The heartbeat only counts when the service echoes its token, so Render's
  own "waking up" page is not mistaken for a live service.
- **Staying awake while played.** While the tab is visible and the visitor has interacted within 10 minutes, the
  frontend sends a heartbeat every 4 minutes, so the consulate is awake when the inn reports a night to it. Idle or
  hidden tabs send nothing, so the services still sleep and the free hours are spared. 750 hours cover one service
  awake all month, or both for about 15 days: suspensions only happen under sustained traffic.
- **Resetting the demo.** Restart both services from their Render dashboard pages (state is in memory).
- **Logs.** Render dashboard → service → *Logs*.

## CI

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on pushes to `main` and `deployment/web` and on pull
requests: Spotless, Checkstyle, compile, tests (JDK 25), the frontend production build (Node 24) and both Docker images.
`.gitlab-ci.yml` is unchanged.

## Asset licence: action needed before going public

The UI uses the *RPG UI pack* by Franuka. Its terms allow use in commercial and non-commercial projects and editing,
but say the pack **may not be redistributed as is**, and invite the author to be contacted for specific cases
(`web/src/assets/RPG UI pack (by Franuka)/License and details.txt`).

- Shipping the images inside the deployed game is the intended use and is compliant. The demo credits the author with
  a link to https://franuka.itch.io/, as the terms ask.
- Keeping 58 original files of the pack (images, fonts and the licence file) in a **public** Git repository is a
  redistribution "as is", and they remain in the history.

Compliant options (choose one before making the site public):

1. **Ask the author's permission** to keep the files in the public repository (franukai@gmail.com or the contacts in
   the licence file). Keeps the repository public and unchanged.
2. **Make the GitHub repository private.** Render and Vercel deploy private repositories of a personal account; the
   public demo stays compliant. The code is no longer browsable.
3. **Keep the code public without the pack.** Move the pack files out of the public repository (for example into a
   private repository fetched at build time). Only stops redistribution from now on, because the history still
   contains them: on its own it is not sufficient, unless combined with option 1 or 2.

Options 1 or 2 are the simplest compliant paths.
