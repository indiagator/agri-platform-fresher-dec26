# Agri Platform

A bridge between India and farms in Russia: Indian buyers purchase what the farms grow, Indian workers find jobs on them, and the farms
rent the machines they need. Later, Indian investors will fund farm projects.

**This is a training project that every batch builds on.** This batch builds the base: catalogue, orders, documents, logistics, machinery,
manpower and invoices, in eight groups. What comes after is in [Where this is going](docs/product.md).

**Sample data only.** No real people, companies, payments or documents. The product has no AI features.

## Run it

You need Java 21, Node 22 or later, and Docker.

```bash
docker compose up -d                          # 1. the database
cd backend && ./mvnw spring-boot:run          # 2. the backend, http://localhost:8090
cd frontend && npm install && npm run dev     # 3. the frontend, http://localhost:5180 (in a second terminal)
```

On Windows, use `mvnw.cmd` in place of `./mvnw`. Open http://localhost:5180. Every module's page already works on the fixed sample records (`docs/contracts.md` section 7); your group
replaces the sample behind it with the real thing. The **Example** page shows a small finished module.

Run the tests with `./mvnw verify` in `backend`. Docker must be running.

The repository is https://github.com/indiagator/agri-platform-fresher-dec26.

## Dates

| When | What |
|---|---|
| Sun 3 Jan 2027, 23:59 IST | Intent, spec and plan in the smithy; your module's `api` package reviewed |
| Fri 8 Jan | Your build task: the real thing behind your module's mockup |
| Mon 11 Jan | All modules run together: the sample story, end to end |
| Wed 13 Jan | Fixes, write-ups and the final demo |

## Read these before you write code

1. [Where this is going](docs/product.md): the whole product, and your module's place in it
2. [Shared data model and API rules](docs/shared-data-model.md): who owns what, and what the modules agree on
3. [Contracts between modules](docs/contracts.md): the exact interfaces, web addresses and sample records
4. [How we work in this repository](CONTRIBUTING.md): branches, pull requests, daily habits
5. [Connect your agent to the smithy](docs/smithy.md): tasks, specs, write-ups and questions

## Where things are

| Folder | Owner |
|---|---|
| `documents` | Group 1 |
| `logistics` | Group 2 |
| `manpower` | Group 3 |
| `orders` | Group 4 |
| `core` | Group 5 |
| `machinery` | Group 6 |
| `catalogue` | Group 7 |
| `billing` | Group 8 |
| `integration`, `shared`, everything outside the modules | Integration |
| `example` | A small finished module to copy from; removed before 11 January |

Each module has a backend folder (`backend/src/main/java/com/agriplatform/<module>`) and a frontend folder
(`frontend/src/modules/<module>`).
