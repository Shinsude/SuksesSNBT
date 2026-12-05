# Admin Dashboard Statistics — 2026-12-06

## Change

The Admin overview previously read at most 10,000 progress rows for average score and activity breakdown. This could silently produce incomplete statistics when the table exceeded that limit.

The overview now:
- obtains the exact total progress count using a count-only query;
- scans progress rows in bounded pages of 1,000;
- calculates score sum/count and activity-type distribution across every returned page;
- fails the overview request with an explicit server error if any page fails, rather than presenting partial aggregates as complete.

## Verification boundary

The regression script checks the pagination and aggregation source contracts. CI must execute that script. No live database volume/performance test or authenticated Preview browser test has been performed. This is an exact full-table aggregation strategy, not a database-side materialized aggregate; response time will increase with table size.

No database schema, Production function, Production database, or Production deployment is changed.
