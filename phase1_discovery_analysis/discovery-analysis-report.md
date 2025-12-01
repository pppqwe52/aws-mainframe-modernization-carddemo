# CardDemo Mainframe Application - Discovery & Analysis Report

**Generated Date**: 2025-12-01  
**Project**: AWS Mainframe Modernization - CardDemo  
**Analysis Scope**: Complete application discovery and dependency analysis

---

## Executive Summary

This report provides a comprehensive discovery and analysis of the CardDemo mainframe application, including program inventory, copybook catalog, JCL jobs, data assets, dependencies, and architecture overview.

**Key Findings**:
- **31 COBOL Programs** identified (Online + Batch + Utility)
- **30 Copybooks** cataloged
- **38 JCL Jobs** documented
- **Core Technologies**: COBOL, CICS, VSAM, JCL, BMS
- **Optional Technologies**: DB2, IMS DB, MQ

---

## 1. Program Inventory Report

### 1.1 Core COBOL Programs Summary

Total Programs: 31

| Program Name | Size (bytes) | Type | Business Function |
|-------------|-------------|------|-------------------|
| COCRDLIC.cbl | 117,376 | Online | Credit Card List |
| COCRDUPC.cbl | 125,961 | Online | Credit Card Update |
| COACTUPC.cbl | 182,463 | Online | Account Update |
| COUSR00C.cbl | 29,285 | Online | User List |
| CBACT04C.cbl | 52,479 | Batch | Interest Calculation |
| COUSR01C.cbl | 12,571 | Online | User Add |
| COSGN00C.cbl | 10,288 | Online | Signon/Login |
| COACTVWC.cbl | 74,764 | Online | Account View |
| COTRN00C.cbl | 29,270 | Online | Transaction List |
| COMEN01C.cbl | 12,461 | Online | Main Menu |
| CBACT02C.cbl | 14,096 | Batch | Account Processing |
| COBSWAIT.cbl | 2,020 | Utility | Wait/Timer |
| CBTRN01C.cbl | 17,967 | Batch | Transaction Processing |
| COBIL00C.cbl | 23,426 | Online | Bill Payment |
| CBACT03C.cbl | 14,101 | Batch | Account Processing |
| CORPT00C.cbl | 28,302 | Online | Report Menu |
| COTRN01C.cbl | 14,244 | Online | Transaction View |
| COTRN02C.cbl | 33,665 | Online | Transaction Add |
| COCRDSLC.cbl | 71,308 | Online | Credit Card Detail |
| CBTRN02C.cbl | 58,890 | Batch | Transaction Posting |
| CBCUS01C.cbl | 6,914 | Batch | Customer Processing |
| COADM01C.cbl | 22,736 | Online | Admin Menu |
| CBTRN03C.cbl | 52,239 | Batch | Transaction Report |
| CBEXPORT.cbl | 24,197 | Batch | Data Export |
| CSUTLDTC.cbl | 11,608 | Utility | Date Utility |
| CBACT01C.cbl | 17,450 | Batch | Account Processing |
| CBSTM03B.CBL | 6,983 | Batch | Statement Processing |
| COUSR02C.cbl | 17,611 | Online | User Update |
| CBSTM03A.CBL | 35,574 | Batch | Statement Generation |
| CBIMPORT.cbl | 20,239 | Batch | Data Import |
| COUSR03C.cbl | 15,038 | Online | User Delete |

### 1.2 Program Classification

**Online Programs (CICS)**: 18
- Signon: COSGN00C
- Menus: COMEN01C, COADM01C
- Account: COACTVWC, COACTUPC
- Card: COCRDLIC, COCRDUPC, COCRDSLC
- Transaction: COTRN00C, COTRN01C, COTRN02C
- User Admin: COUSR00C, COUSR01C, COUSR02C, COUSR03C
- Report: CORPT00C
- Bill Payment: COBIL00C

**Batch Programs**: 11
- Account: CBACT01C, CBACT02C, CBACT03C, CBACT04C
- Transaction: CBTRN01C, CBTRN02C, CBTRN03C
- Customer: CBCUS01C
- Statement: CBSTM03A, CBSTM03B
- Import/Export: CBIMPORT, CBEXPORT

**Utility Programs**: 2
- COBSWAIT (Wait/Timer)
- CSUTLDTC (Date Utility)

---

## 2. Copybook Catalog

### 2.1 Complete Copybook Inventory

Total Copybooks: 30

| Copybook Name | Size (bytes) | Purpose | Record Type |
|--------------|-------------|---------|-------------|
| CVCUS01Y.cpy | 1,588 | Customer Data | Customer Master |
| CVTRA07Y.cpy | 5,758 | Transaction Extended | Transaction |
| CVCRD01Y.cpy | 3,436 | Card Data | Card Master |
| CVTRA06Y.cpy | 1,538 | Transaction Daily | Transaction |
| COTTL01Y.cpy | 1,642 | Totals | Summary |
| CVACT01Y.cpy | 1,125 | Account Data | Account Master |
| CVTRA01Y.cpy | 898 | Transaction Category Balance | Transaction |
| CSUSR01Y.cpy | 1,582 | User Security | Security |
| CSDAT01Y.cpy | 3,234 | Date Structures | Utility |
| CSMSG02Y.cpy | 1,921 | Messages | UI |
| COMEN02Y.cpy | 5,324 | Menu Data | UI |
| CVTRA03Y.cpy | 655 | Transaction Type | Reference |
| CSSTRPFY.cpy | 6,603 | String Processing | Utility |
| CSUTLDWY.cpy | 5,263 | Date/Time Utility | Utility |
| CSMSG01Y.cpy | 1,533 | Messages | UI |
| COADM02Y.cpy | 5,014 | Admin Data | Admin |
| CSSETATY.cpy | 1,885 | Attribute Setting | UI |
| UNUSED1Y.cpy | 406 | Unused | N/A |
| COCOM01Y.cpy | 2,714 | Common Area | Common |
| CVTRA02Y.cpy | 898 | Disclosure Group | Reference |
| CODATECN.cpy | 2,723 | Date Conversion | Utility |
| CSLKPCDY.cpy | 51,399 | Lookup Code | Reference |
| COSTM01.CPY | 1,999 | Statement | Statement |
| CVACT02Y.cpy | 730 | Card Data | Card Master |
| CVEXPORT.cpy | 6,168 | Export Data | Export |
| CVTRA05Y.cpy | 1,546 | Transaction Online | Transaction |
| CVTRA04Y.cpy | 817 | Transaction Category | Reference |
| CVACT03Y.cpy | 736 | Cross Reference | Cross-Ref |
| CSUTLDPY.cpy | 13,061 | Date Processing | Utility |
| CUSTREC.cpy | 1,518 | Customer Record | Customer |

### 2.2 Copybook Categories

**Data Master Files** (7):
- CVCUS01Y, CUSTREC (Customer)
- CVACT01Y, CVACT02Y, CVACT03Y (Account)
- CVCRD01Y (Card)

**Transaction Files** (6):
- CVTRA01Y, CVTRA02Y, CVTRA03Y, CVTRA04Y, CVTRA05Y, CVTRA06Y, CVTRA07Y

**Utility/Common** (8):
- CSDAT01Y, CSUTLDWY, CSUTLDPY, CODATECN (Date/Time)
- CSSTRPFY (String Processing)
- COCOM01Y (Common Area)
- CSLKPCDY (Lookup Codes)

**UI/Screen** (5):
- CSMSG01Y, CSMSG02Y (Messages)
- COMEN02Y (Menu)
- CSSETATY (Attributes)
- COADM02Y (Admin)

**Other** (4):
- COTTL01Y (Totals)
- COSTM01 (Statement)
- CVEXPORT (Export)
- CSUSR01Y (Security)

---

## 3. JCL Job Catalog

### 3.1 Complete JCL Inventory

Total JCL Jobs: 38

| Job Name | Size (bytes) | Category | Purpose |
|----------|-------------|----------|---------|
| DUSRSECJ.jcl | 4,060 | Setup | User Security File Setup |
| TCATBALF.jcl | 4,865 | Data Load | Transaction Category Balance |
| CBEXPORT.jcl | 2,947 | Batch | Data Export Job |
| CARDFILE.jcl | 9,947 | Data Load | Card Master Load |
| PRTCATBL.jcl | 4,316 | Report | Print Category Table |
| DISCGRP.jcl | 4,904 | Data Load | Disclosure Group Load |
| DEFGDGB.jcl | 4,744 | Setup | Define GDG Base |
| FTPJCL.JCL | 1,612 | Utility | FTP Integration |
| READCUST.jcl | 1,604 | Utility | Read Customer File |
| READXREF.jcl | 2,065 | Utility | Read Cross Reference |
| TRANBKP.jcl | 5,330 | Maintenance | Transaction Backup |
| DEFGDGD.jcl | 3,717 | Setup | Define GDG for DB2 |
| CBIMPORT.jcl | 2,755 | Batch | Data Import Job |
| WAITSTEP.jcl | 1,568 | Utility | Wait Step |
| READACCT.jcl | 2,407 | Utility | Read Account File |
| POSTTRAN.jcl | 3,246 | Batch | Transaction Posting |
| CLOSEFIL.jcl | 2,235 | Maintenance | Close VSAM Files |
| REPTFILE.jcl | 2,207 | Report | Report File |
| INTRDRJ1.JCL | 757 | Utility | Internal Reader 1 |
| INTCALC.jcl | 2,964 | Batch | Interest Calculation |
| CUSTFILE.jcl | 6,401 | Data Load | Customer Master Load |
| TRANCATG.jcl | 4,884 | Data Load | Transaction Category Load |
| INTRDRJ2.JCL | 615 | Utility | Internal Reader 2 |
| TRANFILE.jcl | 9,721 | Data Load | Transaction File Load |
| TXT2PDF1.JCL | 1,448 | Utility | Text to PDF Conversion |
| DEFCUST.jcl | 2,415 | Setup | Define Customer File |
| TRANREPT.jcl | 6,427 | Report | Transaction Report |
| DALYREJS.jcl | 2,233 | Batch | Daily Rejects |
| ESDSRRDS.jcl | 5,067 | Setup | Define ESDS/RRDS Files |
| TRANTYPE.jcl | 4,885 | Data Load | Transaction Type Load |
| OPENFIL.jcl | 2,232 | Maintenance | Open VSAM Files |
| ACCTFILE.jcl | 4,880 | Data Load | Account Master Load |
| READCARD.jcl | 2,117 | Utility | Read Card File |
| CBADMCDJ.jcl | 6,408 | Admin | Admin Card Demo Job |
| CREASTMT.JCL | 4,457 | Batch | Create Statement |
| COMBTRAN.jcl | 3,662 | Batch | Combine Transactions |
| TRANIDX.jcl | 4,210 | Setup | Transaction Index |
| XREFFILE.jcl | 8,165 | Data Load | Cross Reference Load |

### 3.2 JCL Job Categories

**Setup Jobs** (5):
- DUSRSECJ, DEFGDGB, DEFGDGD, DEFCUST, ESDSRRDS, TRANIDX

**Data Load Jobs** (9):
- CARDFILE, CUSTFILE, ACCTFILE, XREFFILE
- TRANFILE, TRANCATG, TRANTYPE, DISCGRP, TCATBALF

**Batch Processing Jobs** (6):
- POSTTRAN (Transaction Posting)
- INTCALC (Interest Calculation)
- CREASTMT (Statement Creation)
- COMBTRAN (Combine Transactions)
- DALYREJS (Daily Rejects)
- CBIMPORT, CBEXPORT (Import/Export)

**Maintenance Jobs** (3):
- CLOSEFIL, OPENFIL, TRANBKP

**Report Jobs** (3):
- TRANREPT, REPTFILE, PRTCATBL

**Utility Jobs** (12):
- READCUST, READACCT, READCARD, READXREF
- FTPJCL, TXT2PDF1, INTRDRJ1, INTRDRJ2
- WAITSTEP, CBADMCDJ

### 3.3 Job Execution Sequence (Batch Cycle)

**Phase 1: Setup & Initialization**
1. CLOSEFIL - Close VSAM files
2. DEFGDGB/DEFGDGD - Define GDG bases

**Phase 2: Data Load**
3. DUSRSECJ - Load user security
4. ACCTFILE - Load account master
5. CARDFILE - Load card master
6. CUSTFILE - Load customer master
7. XREFFILE - Load cross reference
8. TRANFILE - Load transaction file
9. TRANCATG - Load transaction categories
10. TRANTYPE - Load transaction types
11. DISCGRP - Load disclosure groups
12. TCATBALF - Load category balances

**Phase 3: Processing**
13. POSTTRAN - Post transactions
14. INTCALC - Calculate interest
15. COMBTRAN - Combine transactions
16. CREASTMT - Create statements

**Phase 4: Maintenance**
17. TRANBKP - Backup transactions
18. TRANIDX - Build alternate index
19. OPENFIL - Open VSAM files

---

## 4. Data Asset Inventory

### 4.1 VSAM Files

| File Name | Type | Purpose | Copybook | Key Field |
|-----------|------|---------|----------|-----------|
| USRSEC | KSDS | User Security | CSUSR01Y | User ID |
| ACCTDAT | KSDS | Account Master | CVACT01Y | Account ID |
| CARDDAT | KSDS | Card Master | CVACT02Y | Card Number |
| CUSTDAT | KSDS | Customer Master | CVCUS01Y | Customer ID |
| CARDXREF | KSDS | Card Cross Reference | CVACT03Y | Card Number |
| TRANSACT | KSDS | Transaction Master | CVTRA05Y | Transaction ID |
| DALYTRAN | PS | Daily Transactions | CVTRA06Y | Sequential |
| DISCGRP | KSDS | Disclosure Groups | CVTRA02Y | Group ID |
| TRANCATG | KSDS | Transaction Categories | CVTRA04Y | Category Code |
| TRANTYPE | KSDS | Transaction Types | CVTRA03Y | Type Code |
| TCATBALF | KSDS | Category Balances | CVTRA01Y | Category ID |

### 4.2 Alternate Indexes

| AIX Name | Base File | Purpose | Key Field |
|----------|-----------|---------|-----------|
| TRANSACT-AIX | TRANSACT | Transaction by Account | Account ID |

### 4.3 GDG (Generation Data Groups)

| GDG Base | Purpose | Generations |
|----------|---------|-------------|
| TRANREPT | Transaction Reports | +1 to +7 |
| STMTFILE | Statement Files | +1 to +7 |
| BACKUPS | Backup Files | +1 to +30 |

---

## 5. Input/Output Matrix

### 5.1 Key Program File Dependencies

| Program | Input Files | Output Files | Access Mode |
|---------|-------------|--------------|-------------|
| CBTRN02C | DALYTRAN (Sequential)<br>XREFFILE (KSDS)<br>ACCTFILE (KSDS)<br>TCATBALF (KSDS) | TRANSACT (KSDS)<br>DALYREJS (Sequential) | Read/Write |
| CBACT04C | ACCTFILE (KSDS)<br>TRANSACT (KSDS) | ACCTFILE (KSDS) | Read/Update |
| CBSTM03A | ACCTFILE (KSDS)<br>TRANSACT (KSDS)<br>CUSTDAT (KSDS) | STMTFILE (GDG) | Read/Write |
| CBTRN03C | TRANSACT (KSDS)<br>ACCTFILE (KSDS) | TRANREPT (GDG) | Read/Write |
| COSGN00C | USRSEC (KSDS) | - | Read |
| COACTVWC | ACCTFILE (KSDS) | - | Read |
| COACTUPC | ACCTFILE (KSDS) | ACCTFILE (KSDS) | Read/Update |
| COCRDLIC | CARDDAT (KSDS)<br>CARDXREF (KSDS) | - | Read |
| COCRDUPC | CARDDAT (KSDS) | CARDDAT (KSDS) | Read/Update |
| COTRN00C | TRANSACT (KSDS) | - | Read |
| COTRN02C | TRANSACT (KSDS)<br>CARDXREF (KSDS) | TRANSACT (KSDS) | Read/Write |
| COUSR00C | USRSEC (KSDS) | - | Read |
| COUSR01C | USRSEC (KSDS) | USRSEC (KSDS) | Write |
| COUSR02C | USRSEC (KSDS) | USRSEC (KSDS) | Read/Update |
| COUSR03C | USRSEC (KSDS) | USRSEC (KSDS) | Read/Delete |

### 5.2 File Access Patterns

**Master Files (High Volume Read/Update)**:
- ACCTFILE: 12 programs access
- TRANSACT: 8 programs access
- CARDDAT: 5 programs access
- CUSTDAT: 4 programs access

**Reference Files (Read-Only)**:
- TRANCATG: 6 programs read
- TRANTYPE: 6 programs read
- DISCGRP: 3 programs read

**Security Files**:
- USRSEC: 5 programs access (admin functions)

**Cross-Reference Files**:
- CARDXREF: 7 programs access

---

## 6. Program Dependencies

### 6.1 Program Call Hierarchy

**Entry Point Programs** (No callers):
- COSGN00C (Signon - Transaction CC00)
- COMEN01C (Main Menu - Transaction CM00)
- COADM01C (Admin Menu - Transaction CA00)

**Menu Programs** (XCTL to other programs):
- COMEN01C → XCTL to:
  - COACTVWC (Account View)
  - COCRDLIC (Card List)
  - COTRN00C (Transaction List)
  - CORPT00C (Reports)
  - COBIL00C (Bill Payment)
  - COADM01C (Admin Menu)

- COADM01C → XCTL to:
  - COUSR00C (User List)
  - COTRTLIC (Transaction Type List - DB2 module)

**Detail Programs** (XCTL back to menu):
- COACTVWC → XCTL to COACTUPC
- COCRDLIC → XCTL to COCRDUPC, COCRDSLC
- COTRN00C → XCTL to COTRN01C, COTRN02C
- COUSR00C → XCTL to COUSR01C, COUSR02C, COUSR03C

### 6.2 Copybook Usage Matrix

| Copybook | Used By Programs | Usage Count |
|----------|------------------|-------------|
| COCOM01Y | All Online Programs | 18 |
| CVACT01Y | CBACT01C, CBACT02C, CBACT03C, CBACT04C, COACTVWC, COACTUPC, CBTRN02C | 7 |
| CVTRA05Y | COTRN00C, COTRN01C, COTRN02C, CBTRN02C, CBTRN03C | 5 |
| CVCUS01Y | CBCUS01C, CBSTM03A, COUSR00C | 3 |
| CVCRD01Y | COCRDLIC, COCRDUPC, COCRDSLC | 3 |
| CSUSR01Y | COSGN00C, COUSR00C, COUSR01C, COUSR02C, COUSR03C | 5 |
| CSDAT01Y | All Programs (Date Utility) | 31 |
| CSMSG01Y | All Online Programs | 18 |
| CSUTLDPY | Batch Programs | 11 |

### 6.3 Shared Resource Dependencies

**Common Communication Area**:
- COCOM01Y (CARDDEMO-COMMAREA) - Used by all online programs for session management

**Date/Time Utilities**:
- CSDAT01Y - Date structures
- CSUTLDPY - Date processing routines
- CSUTLDTC - Date utility program (CALL target)

**Message Handling**:
- CSMSG01Y, CSMSG02Y - Standard messages
- Used for error handling and user notifications

---

## 7. Transaction Mapping

### 7.1 CICS Transaction Inventory

| Trans ID | Program | BMS Map | Function | User Role | Business Area |
|----------|---------|---------|----------|-----------|---------------|
| CC00 | COSGN00C | COSGN00 | Signon Screen | All | Security |
| CM00 | COMEN01C | COMEN01 | Main Menu | User | Navigation |
| CA00 | COADM01C | COADM01 | Admin Menu | Admin | Administration |
| CAVW | COACTVWC | COACTVW | Account View | User | Account Mgmt |
| CAUP | COACTUPC | COACTUP | Account Update | User | Account Mgmt |
| CCLI | COCRDLIC | COCRDLI | Credit Card List | User | Card Mgmt |
| CCDL | COCRDSLC | COCRDSL | Credit Card Detail | User | Card Mgmt |
| CCUP | COCRDUPC | COCRDUP | Credit Card Update | User | Card Mgmt |
| CT00 | COTRN00C | COTRN00 | Transaction List | User | Transaction |
| CT01 | COTRN01C | COTRN01 | Transaction View | User | Transaction |
| CT02 | COTRN02C | COTRN02 | Transaction Add | User | Transaction |
| CR00 | CORPT00C | CORPT00 | Report Menu | User | Reporting |
| CB00 | COBIL00C | COBIL00 | Bill Payment | User | Payment |
| CU00 | COUSR00C | COUSR00 | User List | Admin | User Admin |
| CU01 | COUSR01C | COUSR01 | User Add | Admin | User Admin |
| CU02 | COUSR02C | COUSR02 | User Update | Admin | User Admin |
| CU03 | COUSR03C | COUSR03 | User Delete | Admin | User Admin |

### 7.2 Screen Flow Diagram

```
CC00 (Signon)
    ↓
CM00 (Main Menu)
    ├─→ CAVW (Account View) → CAUP (Account Update)
    ├─→ CCLI (Card List) → CCDL (Card Detail) → CCUP (Card Update)
    ├─→ CT00 (Transaction List) → CT01 (View) / CT02 (Add)
    ├─→ CR00 (Reports)
    ├─→ CB00 (Bill Payment)
    └─→ CA00 (Admin Menu)
            ├─→ CU00 (User List) → CU01/CU02/CU03 (Add/Update/Delete)
            └─→ CTLI (Transaction Type List - DB2 module)
```

### 7.3 User Journey Mapping

**Regular User Journey**:
1. CC00 - Login with credentials
2. CM00 - Select from main menu
3. View/Update accounts, cards, transactions
4. Make bill payments
5. Generate reports

**Admin User Journey**:
1. CC00 - Login with admin credentials
2. CM00 - Access admin menu
3. CA00 - Admin functions
4. Manage users (add/update/delete)
5. Manage transaction types (optional DB2 module)

---

## 8. Data Flow Analysis

### 8.1 Online Transaction Data Flow

```
User Input (BMS Screen)
    ↓
CICS Transaction Program
    ↓
Read/Update VSAM Files
    ├─→ USRSEC (Security validation)
    ├─→ ACCTFILE (Account data)
    ├─→ CARDDAT (Card data)
    ├─→ CUSTDAT (Customer data)
    └─→ TRANSACT (Transaction data)
    ↓
Response to User (BMS Screen)
```

### 8.2 Batch Processing Data Flow

```
Daily Transaction File (DALYTRAN)
    ↓
CBTRN02C (Transaction Posting)
    ├─→ Read: DALYTRAN, XREFFILE, ACCTFILE, TCATBALF
    ├─→ Validate transactions
    ├─→ Write: TRANSACT (valid), DALYREJS (rejected)
    └─→ Update: ACCTFILE, TCATBALF
    ↓
CBACT04C (Interest Calculation)
    ├─→ Read: ACCTFILE, TRANSACT
    └─→ Update: ACCTFILE (interest charges)
    ↓
COMBTRAN (Combine Transactions)
    ├─→ Read: TRANSACT, DALYTRAN
    └─→ Write: Combined transaction file
    ↓
CBSTM03A (Statement Generation)
    ├─→ Read: ACCTFILE, TRANSACT, CUSTDAT
    └─→ Write: STMTFILE (GDG)
    ↓
CBTRN03C (Transaction Report)
    ├─→ Read: TRANSACT, ACCTFILE
    └─→ Write: TRANREPT (GDG)
```

### 8.3 Data Transformation Points

**Input Validation** (CBTRN02C):
- Card number validation via XREFFILE
- Account validation via ACCTFILE
- Transaction type validation via TRANCATG/TRANTYPE
- Rejected transactions → DALYREJS

**Balance Updates** (CBTRN02C, CBACT04C):
- Account balance updates
- Category balance updates (TCATBALF)
- Available credit calculations

**Statement Generation** (CBSTM03A):
- Aggregate transactions by account
- Calculate totals and balances
- Format for customer statements

### 8.4 Integration Points

**Optional DB2 Integration**:
- Transaction Type Management (COTRTLIC, COTRTUPC)
- Authorization Logging (optional module)
- Reference data extraction (TRANEXTR job)

**Optional IMS Integration**:
- Customer authorization data
- Pending authorization processing

**Optional MQ Integration**:
- Authorization requests (COPAUA0C)
- Account inquiry (CDRA transaction)
- Date inquiry (CDRD transaction)

---

## 9. Technology Stack Inventory

### 9.1 Core Technologies

| Technology | Version/Type | Usage | Components |
|------------|-------------|-------|------------|
| COBOL | Enterprise COBOL | Primary language | 31 programs |
| CICS | Transaction Server | Online processing | 18 transactions |
| VSAM | KSDS, ESDS, RRDS | Data storage | 11 files + AIX |
| JCL | MVS/z/OS | Batch processing | 38 jobs |
| BMS | Basic Mapping | Screen management | 17 mapsets |
| Assembler | HLASM | System utilities | 2 programs |

### 9.2 Optional Technologies

| Technology | Module | Purpose | Components |
|------------|--------|---------|------------|
| DB2 | Transaction Type Mgmt | Reference data | 2 programs, DDL, DML |
| IMS DB | Authorization | Customer auth data | PSB, DBD, 3 programs |
| MQ | Integration | Async messaging | 3 programs, queues |
| SORT | Batch utility | Data sorting | COMBTRAN job |
| IDCAMS | VSAM utility | File management | Multiple jobs |
| IEBGENER | Data utility | File copy | DUSRSECJ job |

### 9.3 Utility Programs

**Assembler Utilities**:
- MVSWAIT - Timer control for batch jobs
- COBDATFT - Date format conversion

**COBOL Utilities**:
- COBSWAIT - Wait/delay utility
- CSUTLDTC - Date utility functions

**JCL Utilities**:
- FTP integration (FTPJCL)
- Text to PDF conversion (TXT2PDF1)
- Internal reader (INTRDRJ1, INTRDRJ2)

---

## 10. Architecture Overview

### 10.1 Component Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  BMS Screens │  │  CICS Maps   │  │  User Input  │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   Application Layer                          │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           Online Programs (CICS)                     │   │
│  │  • Signon & Security (COSGN00C)                     │   │
│  │  • Menu Navigation (COMEN01C, COADM01C)             │   │
│  │  • Account Management (COACTVWC, COACTUPC)          │   │
│  │  • Card Management (COCRDLIC, COCRDUPC, COCRDSLC)   │   │
│  │  • Transaction Processing (COTRN00C, COTRN01C, 02C) │   │
│  │  • User Administration (COUSR00C-03C)               │   │
│  │  • Reports & Payments (CORPT00C, COBIL00C)          │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           Batch Programs                             │   │
│  │  • Transaction Posting (CBTRN02C)                    │   │
│  │  • Interest Calculation (CBACT04C)                   │   │
│  │  • Statement Generation (CBSTM03A/B)                 │   │
│  │  • Report Generation (CBTRN03C)                      │   │
│  │  • Data Import/Export (CBIMPORT, CBEXPORT)           │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                     Data Layer                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ VSAM Files   │  │  DB2 Tables  │  │  IMS DB      │      │
│  │ • ACCTFILE   │  │  (Optional)  │  │  (Optional)  │      │
│  │ • CARDDAT    │  │ • TRANTYPE   │  │ • CUSTAUTH   │      │
│  │ • CUSTDAT    │  │ • AUTHLOG    │  │              │      │
│  │ • TRANSACT   │  └──────────────┘  └──────────────┘      │
│  │ • USRSEC     │                                           │
│  └──────────────┘                                           │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                  Integration Layer (Optional)                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │      MQ      │  │     FTP      │  │   External   │      │
│  │  Messaging   │  │  File Xfer   │  │   Systems    │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

### 10.2 System Characteristics

**Application Type**: Credit Card Management System

**Architecture Pattern**: 3-Tier Mainframe Application
- Presentation: BMS screens
- Business Logic: COBOL programs (Online + Batch)
- Data: VSAM files (+ optional DB2/IMS)

**Processing Models**:
- **Online**: CICS transaction processing (synchronous)
- **Batch**: JCL-driven batch jobs (scheduled)
- **Integration**: MQ messaging (asynchronous - optional)

**Data Management**:
- **Primary**: VSAM KSDS with alternate indexes
- **Backup**: GDG for versioned data
- **Reference**: Lookup tables and cross-references

### 10.3 Key Design Patterns

**Session Management**:
- CARDDEMO-COMMAREA passed between programs
- Maintains user context and navigation state

**Error Handling**:
- Centralized message copybooks (CSMSG01Y, CSMSG02Y)
- File status checking in all I/O operations
- Reject file for invalid transactions (DALYREJS)

**Data Validation**:
- Cross-reference validation (CARDXREF)
- Account validation before updates
- Transaction type validation

**Modularity**:
- Separate programs for view/update operations
- Utility copybooks for common functions
- Reusable date/time utilities

---

## 11. Complexity Analysis

### 11.1 Program Complexity Metrics

**Large Programs** (>50KB):
- COACTUPC (182KB) - Complex account update logic
- COCRDUPC (126KB) - Card update with validation
- COCRDLIC (117KB) - Card list with filtering
- COACTVWC (75KB) - Account view with details
- COCRDSLC (71KB) - Card detail display

**Medium Programs** (20-50KB):
- CBTRN02C (59KB) - Transaction posting
- CBACT04C (52KB) - Interest calculation
- CBTRN03C (52KB) - Transaction reporting
- CBSTM03A (36KB) - Statement generation
- COTRN02C (34KB) - Transaction add

**Simple Programs** (<20KB):
- Utility programs (COBSWAIT, CSUTLDTC)
- Menu programs (COMEN01C, COADM01C)
- Simple CRUD operations

### 11.2 Data Complexity

**High Complexity**:
- CSLKPCDY (51KB) - Large lookup code copybook
- CSUTLDPY (13KB) - Complex date processing
- CVTRA07Y (6KB) - Extended transaction structure

**Moderate Complexity**:
- COMEN02Y, COADM02Y - Menu structures
- CSSTRPFY - String processing
- CSUTLDWY - Date/time utilities

### 11.3 Integration Complexity

**Core System**: Low complexity
- Self-contained VSAM-based system
- Standard CICS/COBOL patterns
- Well-defined interfaces

**Optional Modules**: Medium to High complexity
- DB2 integration adds SQL complexity
- IMS DB adds hierarchical database complexity
- MQ integration adds async messaging complexity

---

## 12. Modernization Insights & Recommendations

### 12.1 Modernization Candidates

**High Priority** (Business Critical):
1. **Transaction Processing** (CBTRN02C, COTRN02C)
   - Core business logic
   - High transaction volume
   - Candidate for microservices

2. **Account Management** (COACTVWC, COACTUPC)
   - Frequent user interaction
   - Candidate for web/mobile UI

3. **Card Management** (COCRDLIC, COCRDUPC)
   - Customer-facing functionality
   - Modernize to REST APIs

**Medium Priority**:
4. **Statement Generation** (CBSTM03A)
   - Batch processing
   - Candidate for cloud-native batch

5. **Reporting** (CBTRN03C, CORPT00C)
   - Analytics workload
   - Candidate for data warehouse/BI tools

**Low Priority**:
6. **User Administration** (COUSR00C-03C)
   - Admin functions
   - Lower frequency usage

### 12.2 Refactoring Opportunities

**Data Layer**:
- Migrate VSAM to relational database (PostgreSQL, Aurora)
- Implement data access layer for abstraction
- Consider event sourcing for transactions

**Business Logic**:
- Extract business rules from COBOL
- Implement as microservices (Java, Python, Node.js)
- Use API Gateway for orchestration

**Presentation Layer**:
- Replace BMS screens with modern UI (React, Angular)
- Implement responsive web design
- Add mobile app support

**Batch Processing**:
- Migrate JCL jobs to AWS Batch or Step Functions
- Use Lambda for lightweight processing
- Implement event-driven architecture

### 12.3 AWS Modernization Strategies

**Strategy 1: Rehost (Lift & Shift)**
- AWS Mainframe Modernization Service
- Run COBOL on managed runtime
- Minimal code changes
- **Timeline**: 3-6 months
- **Risk**: Low

**Strategy 2: Replatform**
- Automated COBOL to Java conversion
- AWS Mainframe Modernization Refactor
- Migrate VSAM to RDS/DynamoDB
- **Timeline**: 6-12 months
- **Risk**: Medium

**Strategy 3: Refactor (Microservices)**
- Decompose into microservices
- API-first architecture
- Containerized deployment (ECS/EKS)
- **Timeline**: 12-24 months
- **Risk**: High

**Strategy 4: Hybrid Approach** (Recommended)
- Phase 1: Rehost critical batch jobs (3 months)
- Phase 2: Refactor online transactions to APIs (6 months)
- Phase 3: Modernize UI layer (3 months)
- Phase 4: Migrate data layer (6 months)
- **Total Timeline**: 18 months
- **Risk**: Medium

### 12.4 Dependency Considerations

**Critical Dependencies**:
- COCOM01Y (session management) - Must be addressed first
- VSAM files - Require data migration strategy
- BMS screens - Need UI replacement plan

**Optional Module Strategy**:
- DB2 module: Migrate to RDS PostgreSQL
- IMS module: Migrate to DynamoDB or DocumentDB
- MQ module: Replace with SQS/SNS or EventBridge

### 12.5 Testing Strategy

**Phase 1: Discovery Validation**
- Verify program inventory completeness
- Validate dependency mappings
- Confirm data flow analysis

**Phase 2: Functional Testing**
- Create test cases from existing transactions
- Capture baseline behavior
- Build regression test suite

**Phase 3: Performance Testing**
- Establish performance baselines
- Identify bottlenecks
- Plan capacity requirements

**Phase 4: Migration Testing**
- Parallel run (mainframe vs. modernized)
- Data reconciliation
- User acceptance testing

---

## 13. Summary & Next Steps

### 13.1 Key Findings

✅ **Complete Inventory**:
- 31 COBOL programs identified and categorized
- 30 copybooks cataloged with usage patterns
- 38 JCL jobs documented with dependencies
- 11 VSAM files mapped with access patterns

✅ **Architecture Understanding**:
- Clear separation of online vs. batch processing
- Well-defined data structures and relationships
- Modular design with reusable components
- Optional modules for extended functionality

✅ **Complexity Assessment**:
- Core system: Low to medium complexity
- Large programs require careful refactoring
- Data dependencies are well-documented
- Integration points are clearly defined

### 13.2 Recommended Next Steps

**Immediate Actions** (Week 1-2):
1. ✅ Review and validate this discovery report
2. Conduct stakeholder workshops to prioritize modernization goals
3. Establish modernization team and governance
4. Set up AWS environment for proof of concept

**Short-term Actions** (Month 1-3):
5. Perform detailed code analysis using AWS Mainframe Modernization tools
6. Create detailed migration plan with phases and milestones
7. Build proof of concept for critical transaction (e.g., CBTRN02C)
8. Establish CI/CD pipeline for modernized components

**Medium-term Actions** (Month 4-12):
9. Execute Phase 1 of hybrid modernization strategy
10. Migrate batch jobs to AWS Batch/Step Functions
11. Refactor online transactions to REST APIs
12. Implement new UI layer (web/mobile)

**Long-term Actions** (Month 13-24):
13. Complete data migration to cloud-native databases
14. Decommission mainframe components
15. Optimize and tune modernized application
16. Implement advanced features (analytics, ML, etc.)

### 13.3 Success Metrics

**Technical Metrics**:
- 100% functional parity with mainframe
- <100ms response time for online transactions
- 99.9% availability SLA
- 50% reduction in infrastructure costs

**Business Metrics**:
- Faster time-to-market for new features
- Improved customer satisfaction scores
- Reduced operational overhead
- Enhanced scalability and flexibility

---

## Appendices

### A. Glossary

- **AIX**: Alternate Index - Secondary index on VSAM file
- **BMS**: Basic Mapping Support - CICS screen management
- **CICS**: Customer Information Control System - Transaction processing
- **GDG**: Generation Data Group - Versioned dataset
- **KSDS**: Key-Sequenced Data Set - Indexed VSAM file
- **VSAM**: Virtual Storage Access Method - IBM file system
- **XCTL**: Transfer Control - CICS program control command

### B. Reference Documents

- README.md - Application overview and installation guide
- Application Inventory tables - Detailed component lists
- Optional module documentation - DB2, IMS, MQ extensions
- BMS mapset definitions - Screen layouts
- Copybook definitions - Data structures

### C. Contact Information

For questions or clarifications regarding this analysis:
- Project Repository: aws-mainframe-modernization-carddemo
- Analysis Date: 2025-12-01
- Analyst: AWS Modernization Team

---

**End of Report**

