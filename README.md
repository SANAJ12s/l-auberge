# 🏰 L'Auberge

A full-stack inn management simulation built with Java, Vue.js and modern software engineering principles.

[![Live Demo](https://img.shields.io/badge/Live_Demo-Play_Now-2ea44f?style=for-the-badge)](https://l-auberge-web.vercel.app)

![Java](https://img.shields.io/badge/Java-25-orange?style=flat-square)
![Vue.js](https://img.shields.io/badge/Vue.js-3-42b883?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square)
![Tests](https://img.shields.io/badge/Tests-864_passing-brightgreen?style=flat-square)
![CI](https://img.shields.io/badge/CI-GitHub_Actions-2088FF?style=flat-square)

## 🎮 Live Demo

**[Explore and play L'Auberge](https://l-auberge-web.vercel.app)**

The application is accessible directly from your browser without any local installation.

> The backend services are hosted on free cloud instances. The initial launch may take approximately one minute while the services wake up. The demonstration uses shared and temporary game state.

## 📖 About the Project

L'Auberge is a collaborative full-stack software engineering project developed at Université Laval as part of GLO-4002, Software Quality and Metrics.

Set in a medieval fantasy universe, the application simulates the management of an inn and its interactions with a consulate. Players manage resources, reservations, visitors, services and daily operations while interacting with a complex set of business rules.

Beyond gameplay, the project focuses on designing maintainable, extensible and testable software through object-oriented programming, domain modeling, architectural principles and automated quality assurance.

**University:** Université Laval

**Program:** Software Engineering

**Course:** GLO-4002, Software Quality and Metrics

**Semester:** Fall 2026

**Development team:** Team 104

**Development methodology:** Collaborative and iterative development

## ✨ Core Features

- Interactive inn and consulate management
- Reservation and accommodation management
- Inventory and resource management
- Visitor management
- Amenity subscriptions and service requests
- Night simulation and daily operations
- Generation and transmission of nightly reports
- Consulate hearings and administrative operations
- Communication between independent backend services
- In-memory and SQLite persistence
- Interactive pixel-art graphical interface

## 🏗️ Software Architecture

The application is organized around two independent backend services and a shared web frontend.

### Inn Service

The Inn service is responsible for managing the main business domain of the application, including reservations, accommodation, resources, visitor interactions, amenity subscriptions and nightly operations.

### Consulate Service

The Consulate service manages its own business rules, administrative operations, hearings and information received from the Inn service.

### Frontend

The frontend is developed using Vue.js and Kaplay, providing an interactive graphical environment that communicates with both backend services through REST APIs.

### Layered Architecture

The backend adopts a layered, domain-oriented architecture inspired by hexagonal architecture principles.

**Domain Layer**

Contains the core business logic, entities, value objects, aggregates, domain invariants and business rules.

**Application Layer**

Coordinates application use cases and orchestrates interactions between domain components.

**Infrastructure Layer**

Handles persistence, external service communication and technical implementations.

**Interface Layer**

Exposes application functionality through REST endpoints, data transfer objects and request and response mapping.

This architectural separation improves maintainability, reduces coupling and allows business logic to evolve independently of infrastructure concerns.

## 🧠 Software Engineering Principles

Software quality was a central consideration throughout the development of L'Auberge.

The project provided practical experience applying fundamental software engineering concepts to a substantial and evolving codebase.

### SOLID Principles

- **Single Responsibility Principle (SRP):** Designing classes with focused and clearly defined responsibilities.
- **Open/Closed Principle (OCP):** Supporting new functionality while minimizing modifications to existing implementations.
- **Liskov Substitution Principle (LSP):** Maintaining consistent behavioral contracts between abstractions and implementations.
- **Interface Segregation Principle (ISP):** Defining focused interfaces adapted to the needs of their consumers.
- **Dependency Inversion Principle (DIP):** Depending on abstractions rather than concrete infrastructure implementations.

### Domain-Driven Design (DDD)

Domain-oriented modeling techniques are used to represent business concepts and encapsulate complex business rules.

The design emphasizes:

- Entities and value objects
- Aggregate roots
- Domain invariants
- Repository abstractions
- Business rule encapsulation
- Domain-specific terminology
- Separation between business logic and technical implementation
- Separation between domain behavior and application orchestration

The objective is to create an expressive domain model that represents business behavior rather than simply storing information.

### Object-Oriented Programming

The project emphasizes fundamental object-oriented design concepts:

- Encapsulation
- Abstraction
- Polymorphism
- Composition
- Delegation
- Information hiding
- High cohesion
- Low coupling

### Object-Oriented Design Principles

Additional design principles guided implementation and refactoring decisions:

- Tell, Don't Ask
- Law of Demeter
- Separation of Concerns
- Don't Repeat Yourself (DRY)
- Keep It Simple (KISS)
- Favor composition over inheritance
- Programming to interfaces rather than implementations

These principles support a codebase that is easier to understand, test, maintain and extend.

### Design Patterns

The architecture incorporates recurring software design patterns and techniques, including:

- **Repository Pattern:** Separating persistence operations from business logic.
- **Command Pattern:** Representing operations that can be executed independently.
- **Dependency Injection:** Managing component dependencies through abstractions.
- **Data Transfer Object (DTO):** Structuring information exchanged between application layers and REST interfaces.
- **Mapper Pattern:** Translating between domain objects and external data representations.

## 🧹 Clean Code and Maintainability

Maintainability was addressed throughout the development lifecycle through continuous improvement and refactoring.

Development practices included:

- Meaningful class, method and variable names
- Focused methods and responsibilities
- Explicit business rules
- Reduction of unnecessary duplication
- Consistent code formatting
- Removal of unnecessary complexity
- Continuous refactoring
- Automated static analysis
- Code reviews and constructive feedback
- Management of technical debt

The objective was to produce software that remains understandable and adaptable as new requirements are introduced.

## 🧪 Testing and Quality Assurance

Testing was integrated throughout the development process to validate business behavior, prevent regressions and support confident refactoring.

### Testing Strategy

**Unit Testing**

Validates isolated domain behavior, business rules and individual components.

**Integration Testing**

Verifies interactions between application components and infrastructure implementations.

**Repository Contract Testing**

Validates consistent behavior across different persistence implementations.

**REST API Testing**

Verifies endpoint behavior, HTTP responses and application contracts.

**End-to-End Testing**

Validates complete application workflows, including interactions between the frontend and both backend services.

**Regression Testing**

Ensures that new functionality and refactoring do not introduce unintended changes to existing behavior.

### Testing Practices

- Test-Driven Development (TDD)
- Given, When, Then test structure
- Mocking and dependency isolation
- Boundary value testing
- Exceptional-case testing
- Business rule validation
- Automated regression testing

### Quality Results

- **864 automated Java tests passing**
- **Zero failed Java tests**
- **Zero Checkstyle violations**
- **Spotless formatting checks passed**
- **Frontend production build successful**
- **Four GitHub Actions CI jobs passing**
- **Production gameplay validation successful**

These results were recorded during deployment validation in December 2026.

## 🤝 Teamwork and Collaborative Development

L'Auberge was developed collaboratively by Team 104 as a semester-long software engineering project.

The project was organized into successive development iterations, allowing the team to progressively implement new business capabilities, improve existing functionality and refine architectural decisions.

### Collaborative Practices

- Iterative and incremental development
- Shared ownership of the codebase
- Task decomposition and responsibility distribution
- Feature-based Git branching
- Integration of independently developed features
- Collaborative architectural discussions
- Code reviews and constructive feedback
- Merge conflict resolution
- Continuous testing and integration
- Collective problem-solving
- Continuous improvement of software quality

### Development Workflow

1. Analyze functional requirements and acceptance criteria.
2. Discuss business rules and architectural decisions.
3. Decompose requirements into development tasks.
4. Implement and test individual features.
5. Review and integrate team contributions.
6. Validate functional behavior and software quality.
7. Refactor and improve the implementation.

The project strengthened both technical engineering skills and the ability to collaborate effectively within a shared and evolving software system.

## 🛠️ Technology Stack

### Backend

- Java 25
- Maven
- Jersey
- Eclipse Jetty
- HK2
- REST APIs
- SQLite

### Frontend

- Vue.js 3
- JavaScript
- Kaplay
- Vite
- HTML
- CSS

### Testing and Software Quality

- JUnit 5
- Mockito
- REST Assured
- Checkstyle
- Spotless

### DevOps and Infrastructure

- Docker
- Docker Compose
- Git
- GitLab
- GitHub
- GitHub Actions
- Vercel
- Render

## 🚀 Cloud Deployment

The application was adapted for cloud hosting to provide an accessible demonstration of the complete software system.

The deployment consists of a frontend hosted on Vercel and two independent Java backend services hosted on Render.

### Deployment Architecture

```mermaid
flowchart TD
    A[Web Browser] --> B[Vercel Frontend]
    B --> C[API Proxy]
    C --> D[Render Inn Service]
    C --> E[Render Consulate Service]
    D --> E
    D --> F[Inn State]
    E --> G[Consulate State]
```

### Deployment Features

- Independent Docker-based backend services
- Frontend hosting through Vercel
- Server-side API proxy configuration
- Environment-based configuration
- Health monitoring endpoints
- Origin-secret validation
- API rate limiting
- Request size validation
- Cold-start handling
- Automatic connection retries
- Continuous integration through GitHub Actions

### Application Security

The deployment introduces additional safeguards to protect publicly accessible services and improve application reliability.

These include server-side secret management, origin validation, request size restrictions, rate limiting and cache-control policies for dynamic application state.

Sensitive configuration values are managed through environment variables rather than being embedded in the frontend source code.

### Performance Optimization

The deployment preparation included lossless optimization of graphical resources and production build improvements.

- Frontend production build reduced from **22 MB to 2.3 MB**.
- Spellbook sprite sheets reduced from **19.5 MB to 66 KB**.
- Overall frontend build size reduced by approximately **89.5%**.
- Original visual appearance preserved for the optimized graphical resources.

## ⚙️ Continuous Integration

GitHub Actions automates verification of the application through a continuous integration pipeline.

The pipeline includes:

- Backend compilation
- Automated Java tests
- Code formatting verification
- Static analysis
- Frontend production build
- Docker image validation

Continuous integration helps detect regressions, maintain consistent quality standards and improve confidence in code changes.

## 💻 Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java Development Kit 25
- Maven
- Node.js 24
- npm
- Docker
- Docker Compose
- Git

Third-party graphical resources must be obtained and used in accordance with their respective licenses.

### Clone the Repository

```bash
git clone https://github.com/SANAJ12s/l-auberge.git
cd l-auberge
```

### Run the Application with Docker

```bash
docker compose up --build
```

Docker Compose starts the frontend and both backend services.

### Run Backend Tests

```bash
mvn test
```

### Run Code Quality Checks

```bash
mvn spotless:check checkstyle:check
```

### Install Frontend Dependencies

```bash
cd web
npm ci
```

### Build the Frontend

```bash
npm run build
```

### Start the Frontend in Development Mode

```bash
npm run dev
```

Both backend services must be running for complete gameplay functionality.

For cloud deployment instructions and configuration details, refer to the `DEPLOYMENT.md` file available on the `deployment/web` branch.

## 📚 Learning Outcomes

Through the development of L'Auberge, the team gained practical experience in:

- Software architecture and architectural decision-making
- Domain-Driven Design
- Object-oriented software development
- SOLID principles and design patterns
- RESTful API development
- Frontend and backend integration
- Inter-service communication
- Automated testing and quality assurance
- Test-Driven Development
- Code refactoring and maintainability
- Technical debt management
- Collaborative software development
- Git-based version control workflows
- Continuous integration
- Containerization and cloud deployment
- Application security and performance optimization
- Debugging and technical problem-solving

## 👥 Contributors

Developed collaboratively by **Team 104, Université Laval, Fall 2026**.

L'Auberge represents the collective work of a software engineering team. The repository preserves the original development contributions and academic starter code attribution.

[View all contributors](https://github.com/SANAJ12s/l-auberge/graphs/contributors)

## 🎨 Third-Party Assets

The graphical interface incorporates resources from the [Franuka RPG UI Pack](https://franuka.itch.io/rpg-ui-pack).

All third-party graphical resources remain the property of their respective creators and are subject to their original licensing terms.

These resources are not automatically covered by any license applicable to the project's source code. Permission to redistribute restricted graphical assets separately from the playable application is pending.

## 📝 Development Transparency

AI-assisted tools were used during selected development activities, including design brainstorming, merge conflict resolution, acceptance criteria verification, assistance with DTOs and mappers, and deployment preparation.

The original academic AI usage disclosure and contributor attribution remain applicable to this project.

## 🎓 Academic Context

L'Auberge was developed for educational purposes within the Software Engineering program at Université Laval.

The project demonstrates the practical application of software quality, architectural design, object-oriented programming, automated testing and collaborative development within a substantial software system.

**Built collaboratively. Designed for maintainability. Tested for reliability.**

[🎮 Live Demo](https://l-auberge-web.vercel.app) · [💻 Source Code](https://github.com/SANAJ12s/l-auberge) · [👥 Contributors](https://github.com/SANAJ12s/l-auberge/graphs/contributors)
