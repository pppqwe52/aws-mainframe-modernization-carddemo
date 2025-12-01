# CardDemo - Dependency Diagrams

**Generated**: 2025-12-01

---

## 1. Program Call Hierarchy

```
┌─────────────────────────────────────────────────────────────────┐
│                        Entry Points                              │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
   ┌────▼────┐          ┌────▼────┐          ┌────▼────┐
   │ CC00    │          │ CM00    │          │ CA00    │
   │COSGN00C │          │COMEN01C │          │COADM01C │
   │ Signon  │          │Main Menu│          │Admin    │
   └────┬────┘          └────┬────┘          └────┬────┘
        │                    │                     │
        │              ┌─────┴─────┬───────────────┼──────────┐
        │              │           │               │          │
        │         ┌────▼────┐ ┌───▼────┐    ┌────▼────┐ ┌───▼────┐
        │         │ CAVW    │ │ CCLI   │    │ CU00    │ │ CTLI   │
        │         │COACTVWC │ │COCRDLIC│    │COUSR00C │ │COTRTLIC│
        │         │Acct View│ │Card Lst│    │User List│ │TranType│
        │         └────┬────┘ └───┬────┘    └────┬────┘ └────────┘
        │              │          │               │
        │         ┌────▼────┐ ┌───▼────┐    ┌────┴────┬────────┐
        │         │ CAUP    │ │ CCDL   │    │         │        │
        │         │COACTUPC │ │COCRDSLC│  ┌─▼──┐  ┌──▼─┐  ┌──▼─┐
        │         │Acct Upd │ │Card Dtl│  │CU01│  │CU02│  │CU03│
        │         └─────────┘ └───┬────┘  └────┘  └────┘  └────┘
        │                         │
        │                    ┌────▼────┐
        │                    │ CCUP    │
        │                    │COCRDUPC │
        │                    │Card Upd │
        │                    └─────────┘
        │
        └──────────► (Validates against USRSEC file)
```

---

## 2. Transaction Flow Diagram

```
┌──────────────────────────────────────────────────────────────────┐
│                     User Transaction Flow                         │
└──────────────────────────────────────────────────────────────────┘

User Login
    │
    ▼
┌─────────┐
│  CC00   │ ◄─── Signon Screen
│COSGN00C │      • Validate credentials
└────┬────┘      • Check USRSEC file
     │
     ▼
┌─────────┐
│  CM00   │ ◄─── Main Menu
│COMEN01C │      • Display options
└────┬────┘      • Route to functions
     │
     ├──► Account Management
     │    ┌─────────┐     ┌─────────┐
     │    │  CAVW   │────►│  CAUP   │
     │    │COACTVWC │     │COACTUPC │
     │    └─────────┘     └─────────┘
     │
     ├──► Card Management
     │    ┌─────────┐     ┌─────────┐     ┌─────────┐
     │    │  CCLI   │────►│  CCDL   │────►│  CCUP   │
     │    │COCRDLIC │     │COCRDSLC │     │COCRDUPC │
     │    └─────────┘     └─────────┘     └─────────┘
     │
     ├──► Transaction Processing
     │    ┌─────────┐     ┌─────────┐
     │    │  CT00   │────►│  CT01   │ (View)
     │    │COTRN00C │     │COTRN01C │
     │    └────┬────┘     └─────────┘
     │         │
     │         └─────────►┌─────────┐
     │                    │  CT02   │ (Add)
     │                    │COTRN02C │
     │                    └─────────┘
     │
     ├──► Bill Payment
     │    ┌─────────┐
     │    │  CB00   │
     │    │COBIL00C │
     │    └─────────┘
     │
     ├──► Reports
     │    ┌─────────┐
     │    │  CR00   │
     │    │CORPT00C │
     │    └─────────┘
     │
     └──► Admin Functions (Admin users only)
          ┌─────────┐
          │  CA00   │
          │COADM01C │
          └────┬────┘
               │
               ├──► User Management
               │    ┌─────────┐
               │    │  CU00   │
               │    │COUSR00C │
               │    └────┬────┘
               │         │
               │    ┌────┴────┬────────┐
               │    │         │        │
               │  ┌─▼──┐  ┌──▼─┐  ┌──▼─┐
               │  │CU01│  │CU02│  │CU03│
               │  └────┘  └────┘  └────┘
               │
               └──► Transaction Type Mgmt (DB2)
                    ┌─────────┐
                    │  CTLI   │
                    │COTRTLIC │
                    └─────────┘
```

---

## 3. Batch Processing Flow

```
┌──────────────────────────────────────────────────────────────────┐
│                    Daily Batch Cycle                              │
└──────────────────────────────────────────────────────────────────┘

START OF DAY
    │
    ▼
┌─────────────┐
│ CLOSEFIL    │ ◄─── Close VSAM files for batch
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Data Load   │ ◄─── Load master files
│ Jobs        │      • ACCTFILE
│             │      • CARDFILE
│             │      • CUSTFILE
│             │      • XREFFILE
│             │      • TRANFILE
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ POSTTRAN    │ ◄─── Transaction Posting
│ CBTRN02C    │
└──────┬──────┘
       │
       │  Input:  DALYTRAN (Daily transactions)
       │          XREFFILE (Card cross-ref)
       │          ACCTFILE (Account master)
       │          TCATBALF (Category balances)
       │
       │  Output: TRANSACT (Transaction master)
       │          DALYREJS (Rejected transactions)
       │          ACCTFILE (Updated balances)
       │
       ▼
┌─────────────┐
│ INTCALC     │ ◄─── Interest Calculation
│ CBACT04C    │
└──────┬──────┘
       │
       │  Input:  ACCTFILE (Account master)
       │          TRANSACT (Transaction master)
       │
       │  Output: ACCTFILE (Updated with interest)
       │
       ▼
┌─────────────┐
│ COMBTRAN    │ ◄─── Combine Transactions
│ (SORT)      │
└──────┬──────┘
       │
       │  Input:  TRANSACT (Master)
       │          DALYTRAN (Daily)
       │
       │  Output: Combined transaction file
       │
       ▼
┌─────────────┐
│ CREASTMT    │ ◄─── Statement Generation
│ CBSTM03A    │
└──────┬──────┘
       │
       │  Input:  ACCTFILE (Account master)
       │          TRANSACT (Transactions)
       │          CUSTDAT (Customer data)
       │
       │  Output: STMTFILE (GDG +1)
       │
       ▼
┌─────────────┐
│ TRANREPT    │ ◄─── Transaction Report
│ CBTRN03C    │
└──────┬──────┘
       │
       │  Input:  TRANSACT (Transactions)
       │          ACCTFILE (Account master)
       │
       │  Output: TRANREPT (GDG +1)
       │
       ▼
┌─────────────┐
│ TRANBKP     │ ◄─── Backup Transactions
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ TRANIDX     │ ◄─── Build Alternate Index
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ OPENFIL     │ ◄─── Open VSAM files for online
└──────┬──────┘
       │
       ▼
END OF BATCH
```

---

## 4. Data Dependency Map

```
┌──────────────────────────────────────────────────────────────────┐
│                    VSAM File Dependencies                         │
└──────────────────────────────────────────────────────────────────┘

┌─────────────┐
│  USRSEC     │ ◄─── User Security
│  (KSDS)     │      • COSGN00C (Read)
└──────┬──────┘      • COUSR00C-03C (CRUD)
       │
       │
┌──────▼──────┐
│  ACCTFILE   │ ◄─── Account Master (Most Critical)
│  (KSDS)     │      • COACTVWC (Read)
└──────┬──────┘      • COACTUPC (Update)
       │             • CBACT01C-04C (Batch)
       │             • CBTRN02C (Update)
       │             • CBSTM03A (Read)
       │             • CBTRN03C (Read)
       │
       ├──────────┐
       │          │
┌──────▼──────┐  │  ┌─────────────┐
│  CARDDAT    │  │  │  CUSTDAT    │
│  (KSDS)     │  │  │  (KSDS)     │
└──────┬──────┘  │  └──────┬──────┘
       │         │         │
       │         │         │
┌──────▼─────────▼─────────▼──────┐
│       CARDXREF (KSDS)            │ ◄─── Cross Reference
│       • Links Card to Account    │      • COCRDLIC (Read)
└──────┬───────────────────────────┘      • COCRDUPC (Read)
       │                                   • CBTRN02C (Read)
       │
       │
┌──────▼──────┐
│  TRANSACT   │ ◄─── Transaction Master
│  (KSDS)     │      • COTRN00C-02C (CRUD)
└──────┬──────┘      • CBTRN02C (Write)
       │             • CBACT04C (Read)
       │             • CBSTM03A (Read)
       │             • CBTRN03C (Read)
       │
       │
┌──────▼──────┐
│  DALYTRAN   │ ◄─── Daily Transactions (Input)
│  (PS)       │      • CBTRN02C (Read)
└─────────────┘      • COMBTRAN (Read)


┌─────────────┐
│  TCATBALF   │ ◄─── Transaction Category Balance
│  (KSDS)     │      • CBTRN02C (Update)
└─────────────┘

┌─────────────┐
│  TRANCATG   │ ◄─── Transaction Categories (Reference)
│  (KSDS)     │      • Multiple programs (Read)
└─────────────┘

┌─────────────┐
│  TRANTYPE   │ ◄─── Transaction Types (Reference)
│  (KSDS)     │      • Multiple programs (Read)
└─────────────┘

┌─────────────┐
│  DISCGRP    │ ◄─── Disclosure Groups (Reference)
│  (KSDS)     │      • Multiple programs (Read)
└─────────────┘
```

---

## 5. Copybook Dependency Matrix

```
┌──────────────────────────────────────────────────────────────────┐
│                  Copybook Usage Patterns                          │
└──────────────────────────────────────────────────────────────────┘

COCOM01Y (Common Area)
    │
    ├──► All Online Programs (18)
    │    • Session management
    │    • Navigation state
    │    • User context
    │
    └──► CARDDEMO-COMMAREA structure

CSDAT01Y (Date Structures)
    │
    ├──► All Programs (31)
    │    • Date fields
    │    • Timestamp structures
    │
    └──► Standard date handling

Data Master Copybooks:
    │
    ├──► CVACT01Y (Account)
    │    └──► CBACT01C-04C, COACTVWC, COACTUPC, CBTRN02C
    │
    ├──► CVCRD01Y (Card)
    │    └──► COCRDLIC, COCRDUPC, COCRDSLC
    │
    ├──► CVCUS01Y (Customer)
    │    └──► CBCUS01C, CBSTM03A, COUSR00C
    │
    └──► CSUSR01Y (User Security)
         └──► COSGN00C, COUSR00C-03C

Transaction Copybooks:
    │
    ├──► CVTRA05Y (Online Transaction)
    │    └──► COTRN00C-02C, CBTRN02C
    │
    ├──► CVTRA06Y (Daily Transaction)
    │    └──► CBTRN02C
    │
    └──► CVTRA01Y-04Y (Reference)
         └──► Multiple programs

Utility Copybooks:
    │
    ├──► CSUTLDPY (Date Processing)
    │    └──► All Batch Programs (11)
    │
    ├──► CSSTRPFY (String Processing)
    │    └──► Programs with string manipulation
    │
    └──► CSLKPCDY (Lookup Codes)
         └──► Programs with code validation
```

---

## 6. Integration Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                  Integration Points                               │
└──────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Core CardDemo System                      │
│                                                              │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                 │
│  │  CICS    │  │  Batch   │  │  VSAM    │                 │
│  │ Programs │  │  Jobs    │  │  Files   │                 │
│  └──────────┘  └──────────┘  └──────────┘                 │
└────────┬────────────┬────────────┬────────────────────────┘
         │            │            │
         │            │            │
    ┌────▼────┐  ┌───▼────┐  ┌───▼────┐
    │         │  │        │  │        │
    │  DB2    │  │  IMS   │  │   MQ   │
    │ Module  │  │ Module │  │ Module │
    │         │  │        │  │        │
    └────┬────┘  └───┬────┘  └───┬────┘
         │           │           │
         │           │           │
    ┌────▼───────────▼───────────▼────┐
    │                                  │
    │      Optional Extensions         │
    │                                  │
    │  • Transaction Type Mgmt (DB2)  │
    │  • Authorization (IMS + DB2)    │
    │  • Account Inquiry (MQ)         │
    │  • Date Inquiry (MQ)            │
    │                                  │
    └──────────────────────────────────┘

DB2 Integration:
    ┌─────────────┐
    │  COTRTLIC   │ ◄─── Transaction Type List
    │  COTRTUPC   │ ◄─── Transaction Type Update
    │  TRANEXTR   │ ◄─── Extract to VSAM (Batch)
    └─────────────┘

IMS Integration:
    ┌─────────────┐
    │  COPAUS0C   │ ◄─── Authorization Summary
    │  COPAUS1C   │ ◄─── Authorization Details
    │  COPAUA0C   │ ◄─── Authorization Processing
    └─────────────┘

MQ Integration:
    ┌─────────────┐
    │  CODATE01   │ ◄─── Date Inquiry (CDRD)
    │  COACCT01   │ ◄─── Account Inquiry (CDRA)
    │  COPAUA0C   │ ◄─── Authorization Request
    └─────────────┘
```

---

## 7. Modernization Target Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                  AWS Target Architecture                          │
└──────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                 │
│  │  React   │  │  Mobile  │  │   API    │                 │
│  │   Web    │  │   App    │  │ Gateway  │                 │
│  └──────────┘  └──────────┘  └──────────┘                 │
└────────┬────────────┬────────────┬────────────────────────┘
         │            │            │
         │            │            │
         └────────────┴────────────┘
                      │
┌─────────────────────▼─────────────────────────────────────┐
│                  Application Layer                         │
│  ┌──────────────────────────────────────────────────────┐ │
│  │           Microservices (ECS/EKS)                    │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐          │ │
│  │  │ Account  │  │   Card   │  │  Trans   │          │ │
│  │  │ Service  │  │ Service  │  │ Service  │          │ │
│  │  └──────────┘  └──────────┘  └──────────┘          │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐          │ │
│  │  │   User   │  │  Report  │  │ Payment  │          │ │
│  │  │ Service  │  │ Service  │  │ Service  │          │ │
│  │  └──────────┘  └──────────┘  └──────────┘          │ │
│  └──────────────────────────────────────────────────────┘ │
│                                                            │
│  ┌──────────────────────────────────────────────────────┐ │
│  │           Batch Processing                           │ │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐          │ │
│  │  │   AWS    │  │   Step   │  │  Lambda  │          │ │
│  │  │  Batch   │  │Functions │  │          │          │ │
│  │  └──────────┘  └──────────┘  └──────────┘          │ │
│  └──────────────────────────────────────────────────────┘ │
└────────────────────────┬───────────────────────────────────┘
                         │
┌────────────────────────▼───────────────────────────────────┐
│                    Data Layer                              │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                │
│  │   RDS    │  │ DynamoDB │  │    S3    │                │
│  │PostgreSQL│  │          │  │  (Files) │                │
│  └──────────┘  └──────────┘  └──────────┘                │
└────────────────────────────────────────────────────────────┘
                         │
┌────────────────────────▼───────────────────────────────────┐
│                Integration Layer                           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                │
│  │   SQS    │  │   SNS    │  │EventBridge                │
│  │          │  │          │  │          │                │
│  └──────────┘  └──────────┘  └──────────┘                │
└────────────────────────────────────────────────────────────┘
```

---

**End of Dependency Diagrams**

