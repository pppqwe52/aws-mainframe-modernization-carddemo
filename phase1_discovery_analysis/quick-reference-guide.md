# CardDemo - Quick Reference Guide

**Last Updated**: 2025-12-01

---

## Program Quick Reference

### Online Programs (CICS)

| Trans | Program | Function | Key Files |
|-------|---------|----------|-----------|
| CC00 | COSGN00C | Login | USRSEC |
| CM00 | COMEN01C | Main Menu | - |
| CA00 | COADM01C | Admin Menu | - |
| CAVW | COACTVWC | Account View | ACCTFILE |
| CAUP | COACTUPC | Account Update | ACCTFILE |
| CCLI | COCRDLIC | Card List | CARDDAT, CARDXREF |
| CCDL | COCRDSLC | Card Detail | CARDDAT |
| CCUP | COCRDUPC | Card Update | CARDDAT |
| CT00 | COTRN00C | Transaction List | TRANSACT |
| CT01 | COTRN01C | Transaction View | TRANSACT |
| CT02 | COTRN02C | Transaction Add | TRANSACT, CARDXREF |
| CR00 | CORPT00C | Reports | - |
| CB00 | COBIL00C | Bill Payment | ACCTFILE, TRANSACT |
| CU00 | COUSR00C | User List | USRSEC |
| CU01 | COUSR01C | User Add | USRSEC |
| CU02 | COUSR02C | User Update | USRSEC |
| CU03 | COUSR03C | User Delete | USRSEC |

### Batch Programs

| Program | Function | Input Files | Output Files |
|---------|----------|-------------|--------------|
| CBTRN02C | Transaction Posting | DALYTRAN, XREFFILE, ACCTFILE | TRANSACT, DALYREJS |
| CBACT04C | Interest Calculation | ACCTFILE, TRANSACT | ACCTFILE |
| CBSTM03A | Statement Generation | ACCTFILE, TRANSACT, CUSTDAT | STMTFILE |
| CBTRN03C | Transaction Report | TRANSACT, ACCTFILE | TRANREPT |
| CBACT01C | Account Processing | ACCTFILE | ACCTFILE |
| CBACT02C | Account Processing | ACCTFILE | ACCTFILE |
| CBACT03C | Account Processing | ACCTFILE | ACCTFILE |
| CBTRN01C | Transaction Processing | TRANSACT | TRANSACT |
| CBCUS01C | Customer Processing | CUSTDAT | CUSTDAT |
| CBIMPORT | Data Import | External | VSAM Files |
| CBEXPORT | Data Export | VSAM Files | External |

---

## File Quick Reference

### VSAM Files

| File | Type | Key | Purpose | Size |
|------|------|-----|---------|------|
| USRSEC | KSDS | User ID | User security | Small |
| ACCTFILE | KSDS | Account ID | Account master | Large |
| CARDDAT | KSDS | Card Number | Card master | Large |
| CUSTDAT | KSDS | Customer ID | Customer master | Large |
| CARDXREF | KSDS | Card Number | Card cross-ref | Medium |
| TRANSACT | KSDS | Transaction ID | Transaction master | Very Large |
| TCATBALF | KSDS | Category Key | Category balances | Small |
| TRANCATG | KSDS | Category Code | Transaction categories | Small |
| TRANTYPE | KSDS | Type Code | Transaction types | Small |
| DISCGRP | KSDS | Group ID | Disclosure groups | Small |
| DALYTRAN | PS | Sequential | Daily transactions | Variable |

---

## Copybook Quick Reference

### Data Master Copybooks

| Copybook | Purpose | Record Length | Used By |
|----------|---------|---------------|---------|
| CVACT01Y | Account Data | 300 bytes | 7 programs |
| CVACT02Y | Card Data | 150 bytes | 3 programs |
| CVACT03Y | Cross Reference | 50 bytes | 3 programs |
| CVCUS01Y | Customer Data | 500 bytes | 3 programs |
| CVCRD01Y | Card Detail | 150 bytes | 3 programs |
| CSUSR01Y | User Security | 80 bytes | 5 programs |

### Transaction Copybooks

| Copybook | Purpose | Record Length | Used By |
|----------|---------|---------------|---------|
| CVTRA01Y | Category Balance | 50 bytes | Multiple |
| CVTRA02Y | Disclosure Group | 50 bytes | Multiple |
| CVTRA03Y | Transaction Type | 60 bytes | Multiple |
| CVTRA04Y | Transaction Category | 60 bytes | Multiple |
| CVTRA05Y | Online Transaction | 350 bytes | 5 programs |
| CVTRA06Y | Daily Transaction | 350 bytes | 2 programs |
| CVTRA07Y | Extended Transaction | 350 bytes | Multiple |

### Utility Copybooks

| Copybook | Purpose | Size | Used By |
|----------|---------|------|---------|
| COCOM01Y | Common Area | 2.7KB | All online (18) |
| CSDAT01Y | Date Structures | 3.2KB | All programs (31) |
| CSUTLDPY | Date Processing | 13KB | Batch programs (11) |
| CSUTLDWY | Date/Time Utility | 5.3KB | Multiple |
| CSSTRPFY | String Processing | 6.6KB | Multiple |
| CSLKPCDY | Lookup Codes | 51KB | Multiple |
| CSMSG01Y | Messages | 1.5KB | All online (18) |
| CSMSG02Y | Messages | 1.9KB | Multiple |

---

## JCL Job Quick Reference

### Setup Jobs

| Job | Purpose | Run Frequency |
|-----|---------|---------------|
| DUSRSECJ | User security setup | Initial/As needed |
| DEFGDGB | Define GDG bases | Initial |
| DEFGDGD | Define GDG for DB2 | Initial (DB2 module) |
| DEFCUST | Define customer file | Initial |
| ESDSRRDS | Define ESDS/RRDS | Initial |
| TRANIDX | Build alternate index | Daily (after load) |

### Data Load Jobs

| Job | Purpose | Run Frequency |
|-----|---------|---------------|
| ACCTFILE | Load account master | Daily/As needed |
| CARDFILE | Load card master | Daily/As needed |
| CUSTFILE | Load customer master | Daily/As needed |
| XREFFILE | Load cross reference | Daily/As needed |
| TRANFILE | Load transaction file | Daily |
| TRANCATG | Load transaction categories | As needed |
| TRANTYPE | Load transaction types | As needed |
| DISCGRP | Load disclosure groups | As needed |
| TCATBALF | Load category balances | Daily |

### Batch Processing Jobs

| Job | Purpose | Run Frequency | Sequence |
|-----|---------|---------------|----------|
| CLOSEFIL | Close VSAM files | Daily | 1 |
| POSTTRAN | Post transactions | Daily | 2 |
| INTCALC | Calculate interest | Daily | 3 |
| COMBTRAN | Combine transactions | Daily | 4 |
| CREASTMT | Create statements | Daily | 5 |
| TRANREPT | Transaction report | Daily | 6 |
| TRANBKP | Backup transactions | Daily | 7 |
| OPENFIL | Open VSAM files | Daily | 8 |

---

## Common Tasks

### Starting the Application

1. Ensure VSAM files are open: `OPENFIL.jcl`
2. Access CICS region
3. Enter transaction: `CC00`
4. Login with credentials

### Running Daily Batch

```
1. CLOSEFIL   - Close files
2. POSTTRAN   - Post transactions
3. INTCALC    - Calculate interest
4. COMBTRAN   - Combine transactions
5. CREASTMT   - Generate statements
6. TRANREPT   - Create reports
7. TRANBKP    - Backup data
8. TRANIDX    - Build indexes
9. OPENFIL    - Open files
```

### Adding a New User

1. Login as admin (ADMIN001/PASSWORD)
2. Navigate to Admin Menu (CA00)
3. Select User List (CU00)
4. Select Add User (CU01)
5. Enter user details
6. Submit

### Viewing Account Information

1. Login as user
2. Navigate to Main Menu (CM00)
3. Select Account View (CAVW)
4. Enter account number
5. View details

### Processing Transactions

1. Login as user
2. Navigate to Main Menu (CM00)
3. Select Transaction List (CT00)
4. Select Add Transaction (CT02)
5. Enter transaction details
6. Submit

---

## Error Codes

### File Status Codes

| Code | Meaning | Action |
|------|---------|--------|
| 00 | Successful | Continue |
| 10 | End of file | Normal end |
| 22 | Duplicate key | Check key uniqueness |
| 23 | Record not found | Verify key exists |
| 30 | Permanent error | Check file status |
| 35 | File not found | Verify file allocation |
| 39 | File attribute mismatch | Check file definition |
| 90 | VSAM logic error | Check VSAM status |

### CICS Response Codes

| Code | Meaning | Action |
|------|---------|--------|
| NORMAL | Successful | Continue |
| NOTFND | Record not found | Verify key |
| DUPREC | Duplicate record | Check uniqueness |
| NOTOPEN | File not open | Open file |
| DISABLED | File disabled | Enable file |
| IOERR | I/O error | Check file status |

---

## Performance Tips

### Online Programs

- Use indexed access for VSAM files
- Minimize file I/O operations
- Use COMMAREA efficiently
- Avoid unnecessary screen refreshes

### Batch Programs

- Use sequential access when possible
- Process in sorted order
- Use alternate indexes appropriately
- Implement checkpointing for long jobs

### File Management

- Regular VSAM reorganization
- Monitor file sizes
- Use appropriate buffer sizes
- Implement proper backup strategy

---

## Security

### User Types

| Type | User ID | Password | Access |
|------|---------|----------|--------|
| Admin | ADMIN001 | PASSWORD | Full access |
| User | USER0001 | PASSWORD | User functions |

### Access Control

- User security managed in USRSEC file
- Admin functions require admin role
- Transaction-level security in CICS
- File-level security via RACF

---

## Troubleshooting

### Common Issues

**Issue**: Cannot login
- Check USRSEC file is open
- Verify credentials
- Check CICS region status

**Issue**: File not found
- Verify file is allocated
- Check JCL DD statements
- Ensure file is open (OPENFIL)

**Issue**: Transaction abend
- Check CICS logs
- Verify file status
- Review program logic

**Issue**: Batch job fails
- Check JCL syntax
- Verify file allocations
- Review job log
- Check file status codes

---

## Useful Commands

### CICS Commands

```
CEMT I FILE(filename)     - Inquire file status
CEMT S FILE(filename) OPE - Open file
CEMT S FILE(filename) CLO - Close file
CEMT I PROG(progname)     - Inquire program
CEMT S PROG(progname) NEW - Newcopy program
CEMT I TRAN(tranid)       - Inquire transaction
CEDA VIEW PROG(progname)  - View program definition
```

### VSAM Commands

```
LISTCAT ENT(filename)     - List catalog entry
PRINT INFILE(filename)    - Print file contents
REPRO INFILE(...) OUTFILE(...) - Copy file
DELETE filename CLUSTER   - Delete file
DEFINE CLUSTER(...)       - Define new file
```

---

## Contact & Support

- **Documentation**: See README.md
- **Issues**: Raise in repository
- **Analysis Reports**: 
  - `discovery-analysis-report.md` (Full analysis)
  - `discovery-analysis-executive-summary.md` (Executive summary)
  - `dependency-diagrams.md` (Visual diagrams)

---

**End of Quick Reference Guide**

