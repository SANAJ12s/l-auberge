FROM node:24-alpine

WORKDIR /home/node/app
RUN chown node:node /home/node/app
USER node

# Dependencies first, so they stay cached while only the sources change
COPY --chown=node:node package.json package-lock.json ./
RUN npm ci

COPY --chown=node:node . .
RUN npm run build

EXPOSE 9090
ENTRYPOINT ["npm", "run", "preview", "--", "--host"]
