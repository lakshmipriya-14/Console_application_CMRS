# BuildRight Rental System v4
## Collections + File Persistence + Timestamps

## Compile & Run
```bash
cd src
javac *.java
java RentalApp
```

## What's New in v4 vs v3

| Feature | v3 (Linked Lists) | v4 (Collections + Files) |
|---|---|---|
| Data storage | Manual linked lists | `ArrayList` with streams |
| Data persistence | Lost on exit | Saved to `data/` folder |
| Timestamps | None | `createdAt` + `updatedAt` on all records |
| Audit log | None | Full history of every status change on rentals |
| Overdue detection | None | Automatic overdue rental alerts |
| Monthly revenue | None | Revenue grouped by month |
| Item usage report | None | Most-rented items ranking |
| Cancel rental | None | Customer can cancel PENDING rentals |
| Update profile | None | Customer can update contact/address/password |
| Search | None | Search equipment by keyword, search customers |
| Soft-delete items | Hard delete | Items can be deactivated (not deleted) |
| Backup | None | Auto-backup on every save in `data/backups/` |

## Files Created at Runtime
```
data/
  users.dat       - all user accounts
  items.dat       - all equipment
  rentals.dat     - all rental records
  payments.dat    - all payment records
  operators.dat   - all operator profiles
  agents.dat      - all delivery agent profiles
  counters.dat    - ID counters (so IDs don't reset)
  backups/        - automatic backups on every save
```

## Default Accounts

| Role     | Username  | Password  |
|----------|-----------|-----------|
| Owner    | admin     | admin123  |
| Manager  | manager1  | mgr123    |
| Customer | cust1     | cust123   |
| Customer | cust2     | cust456   |
| Operator | op1       | op1pass   |
| Operator | op2       | op2pass   |
| Operator | op3       | op3pass   |
| Driver   | drv1      | drv1pass  |
| Driver   | drv2      | drv2pass  |

## New Features Explained

### Timestamps
Every record shows when it was created and last updated:
`Created: 15/03/2025 09:00:00  |  Updated: 16/03/2025 14:32:11`

### Audit Log
Every rental keeps a history:
```
[15/03/2025 09:00:00] Rental created. Status: PENDING
[15/03/2025 10:15:22] Status changed: PENDING -> APPROVED
[15/03/2025 10:15:22] Remarks: Approved, operator assigned
[16/03/2025 14:00:00] Status changed: APPROVED -> ACTIVE
[20/03/2025 16:30:00] Extended: 20/03/2025 -> 25/03/2025 (10 days total)
[25/03/2025 17:00:00] Status changed: ACTIVE -> RETURNED
```

### Overdue Detection
System compares today's date against rental end dates.
Any ACTIVE rental past its end date is flagged as overdue.

### Cancel Rental
Customer can cancel their own PENDING rentals before manager approves.

### Monthly Revenue
Groups all PAID payments by month and shows total.

### Item Usage Report
Shows which equipment has been rented most (by completed rentals).

### File Persistence
Data is automatically saved to binary `.dat` files after every change.
On next startup, all data is restored exactly as it was.
