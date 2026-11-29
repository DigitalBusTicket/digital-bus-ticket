# Test Plan

| # | Test case | Input | Expected result | Status |
| --- | --- | --- | --- | --- |
| 1 | Sell ticket on a bus with free seats | valid bus code, payment OK | ticket issued with a seat number | Not run |
| 2 | Sell ticket on a full bus | all seats taken | BusFullException | Not run |
| 3 | Unknown bus code | "XXXX" | InvalidBusCodeException | Not run |
| 4 | Verify a valid ticket | correct reference | accepted, ticket marked used | Not run |
| 5 | Verify the same ticket again | same reference | InvalidTicketException | Not run |
| 6 | Trip finished | driver presses the button | all seats free again | Not run |
| 7 | Export report | sample tickets | CSV totals match | Not run |
| 8 | Failed payment | invalid phone number | no ticket, seat stays free | Not run |
