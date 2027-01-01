# Where this is going

*AI-written draft, 27 December 2026, for Prateek to edit.*

The Agri Platform is a bridge between India and farms in Russia. When it is whole:

- an **Indian buyer** purchases what a farm grows, and follows it through customs to the door;
- an **Indian worker** is recruited, trained and employed on a farm;
- a **farm** rents the machines it needs, near its fields;
- an **Indian investor** funds a farm project and reads how it is doing.

It is a training project. Every batch starts from what the last one left and makes it better. **It runs on invented data: no real people, companies,
payments or investments.**

## What this batch builds: the base

| Your module | Group | Its place in the whole product |
|---|---|---|
| Platform core | 5 | Parties: who everyone is |
| Food trade catalogue, Orders, Payments and invoices | 7, 4, 8 | International trade: from an offer to a paid invoice |
| Trade facilitation (Documents) | 1 | Customs clearance: the papers that let goods cross |
| Logistics | 2 | Logistics: from the farm to the buyer |
| Manpower | 3 | Recruitment and training: a worker finds a job on a farm |
| Machinery | 6 | Machinery rental: a farm finds a tractor |

## What comes next, on top of the base

| Module | What it adds |
|---|---|
| Projects | A farm project, from draft to public listing |
| Investments | An investor's commitment and portfolio, with simulated payments |
| Farm reporting | Progress and spending, reported to investors |
| Farm employment | Arrival, housing, attendance and wages on the farm |
| Quality and inspection, Storage, Market prices | Checks, warehouse space and fair prices, through partners |

**You don't build these.** Leave room for them: keep your `api/` package small and clear, always store the country, and never assume that a company is only
a buyer or a seller.

## Integrate, don't compete

Where a good service already exists, such as marketplaces, freight or price data, we connect to it and don't rebuild it. In this version every such
connection is a stand-in with sample data.
