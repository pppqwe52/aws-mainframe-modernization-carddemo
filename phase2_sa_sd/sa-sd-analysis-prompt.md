# Structured Analysis & Structured Design (SA/SD) Analysis Prompt

## Objective
Perform comprehensive Structured Analysis and Structured Design (SA/SD) for the CardDemo mainframe application to document business logic, process flows, data flows, and system design for modernization planning.

# OUTPUT SHOULD BE CHINESE

---

## Analysis Scope

### 1. Business Logic Analysis
**Task**: Document detailed business logic for each program and transaction

**For Each Program, Identify**:
- **Business Rules**:
  - Validation rules (account validation, card validation, transaction limits)
  - Calculation rules (interest calculation, balance updates, fees)
  - Authorization rules (user permissions, transaction approval)
  - Business constraints (credit limits, date ranges, status codes)

- **Decision Logic**:
  - Conditional processing (IF-THEN-ELSE logic)
  - Case statements (EVALUATE statements)
  - Loop conditions (PERFORM UNTIL)
  - Error handling logic

- **Business Processes**:
  - Transaction posting process
  - Interest calculation process
  - Statement generation process
  - User authentication process
  - Card authorization process

**Deliverable**: Business Logic Document with:
- Business rule catalog
- Decision tables
- Business process descriptions
- Validation matrix

---

### 2. Sequence Diagrams
**Task**: Create sequence diagrams for all major transactions and processes

**Online Transaction Sequences**:
- User Login (CC00 - COSGN00C)
- Account View (CAVW - COACTVWC)
- Account Update (CAUP - COACTUPC)
- Card List (CCLI - COCRDLIC)
- Card Update (CCUP - COCRDUPC)
- Transaction Add (CT02 - COTRN02C)
- Bill Payment (CB00 - COBIL00C)
- User Management (CU00-CU03)

**Batch Process Sequences**:
- Daily Transaction Posting (POSTTRAN - CBTRN02C)
- Interest Calculation (INTCALC - CBACT04C)
- Statement Generation (CREASTMT - CBSTM03A)
- Transaction Report (TRANREPT - CBTRN03C)

**For Each Sequence, Document**:
- Actors (User, System, External System)
- Objects (Programs, Files, Databases)
- Messages (Function calls, File I/O, Database queries)
- Return values
- Error paths
- Alternative flows

**Deliverable**: Sequence Diagrams (UML or PlantUML format) showing:
- Actor interactions
- Program-to-program calls
- File access sequences
- Database operations
- Message flows

---

### 3. Data Flow Diagrams (DFD)
**Task**: Create multi-level Data Flow Diagrams

**Level 0 (Context Diagram)**:
- External entities (Users, Admin, External Systems)
- System boundary
- Major data flows in/out

**Level 1 (System Overview)**:
- Major processes (Login, Account Mgmt, Card Mgmt, Transaction Processing, Reporting)
- Data stores (VSAM files, DB2 tables)
- Data flows between processes

**Level 2 (Detailed Processes)**:
- Sub-processes for each major function
- Detailed data transformations
- File read/write operations
- Validation steps

**For Each DFD Level, Document**:
- Process bubbles (numbered)
- Data stores (files, databases)
- Data flows (arrows with labels)
- External entities (rectangles)
- Data transformations

**Deliverable**: Complete DFD set with:
- Context diagram
- Level 1 diagrams
- Level 2 diagrams for critical processes
- Data dictionary

---

### 4. Process Decomposition
**Task**: Decompose each major process into sub-processes

**Process Hierarchy**:
```
1.0 User Authentication
    1.1 Validate User ID
    1.2 Validate Password
    1.3 Check User Status
    1.4 Create Session
    1.5 Log Access

2.0 Account Management
    2.1 View Account
        2.1.1 Read Account Record
        2.1.2 Format Display
        2.1.3 Show Balance
    2.2 Update Account
        2.2.1 Validate Changes
        2.2.2 Update Record
        2.2.3 Log Changes

3.0 Transaction Processing
    3.1 Add Transaction
        3.1.1 Validate Card
        3.1.2 Check Limits
        3.1.3 Create Transaction
        3.1.4 Update Balance
    3.2 Post Transactions (Batch)
        3.2.1 Read Daily File
        3.2.2 Validate Transaction
        3.2.3 Update Master
        3.2.4 Write Rejects
```

**For Each Process, Document**:
- Process ID and name
- Input data
- Output data
- Processing logic
- Business rules applied
- Error handling

**Deliverable**: Process Specification Document with:
- Process hierarchy
- Process specifications (P-Specs)
- Mini-specifications for primitive processes

---

### 5. Data Dictionary
**Task**: Create comprehensive data dictionary

**For Each Data Element, Document**:
- **Element Name**: Field name
- **Aliases**: Alternative names
- **Description**: Business meaning
- **Data Type**: COBOL type (PIC X, PIC 9, COMP-3, etc.)
- **Length**: Size in bytes
- **Format**: Display format
- **Valid Values**: Range or list
- **Default Value**: Initial value
- **Null Allowed**: Yes/No
- **Source**: Where data originates
- **Usage**: Which programs use it
- **Validation Rules**: Edit checks

**Data Structures**:
- Record layouts (copybooks)
- File structures (VSAM, DB2)
- Screen layouts (BMS maps)
- Message formats

**Deliverable**: Data Dictionary with:
- Element definitions
- Structure definitions
- Cross-reference matrix
- Data lineage

---

### 6. State Transition Diagrams
**Task**: Model state changes for key entities

**Entities to Model**:
- **Account States**:
  - Active → Suspended → Closed
  - Active → Delinquent → Collections
  
- **Card States**:
  - Issued → Active → Blocked → Cancelled
  - Active → Lost/Stolen → Replaced

- **Transaction States**:
  - Pending → Posted → Settled
  - Pending → Rejected
  - Posted → Reversed

- **User Session States**:
  - Not Logged In → Authenticated → Active → Timed Out
  - Authenticated → Locked (failed attempts)

**For Each State Diagram, Document**:
- States (circles/rectangles)
- Transitions (arrows)
- Events triggering transitions
- Actions on transition
- Guard conditions

**Deliverable**: State Transition Diagrams showing:
- All valid states
- All transitions
- Triggering events
- Business rules for transitions

---

### 7. Entity-Relationship Diagrams (ERD)
**Task**: Model data relationships

**Entities**:
- Customer
- Account
- Card
- Transaction
- User
- Transaction Type
- Transaction Category
- Disclosure Group

**Relationships**:
- Customer HAS Account (1:N)
- Account HAS Card (1:N)
- Card HAS Transaction (1:N)
- Account HAS Transaction (1:N)
- Transaction HAS Transaction Type (N:1)
- Transaction HAS Transaction Category (N:1)
- User MANAGES Account (N:M)

**For Each Entity, Document**:
- Entity name
- Primary key
- Attributes
- Relationships
- Cardinality
- Business rules

**Deliverable**: ERD showing:
- All entities
- All relationships
- Cardinality
- Key attributes
- Referential integrity rules

---

### 8. Program Structure Charts
**Task**: Create structure charts for complex programs

**For Each Major Program, Document**:
- **Main Module**: Top-level control
- **Sub-modules**: Called paragraphs/sections
- **Module Hierarchy**: Call tree
- **Data Coupling**: Parameters passed
- **Control Coupling**: Flags and switches
- **Module Cohesion**: Single responsibility
- **Module Coupling**: Dependencies

**Structure Chart Elements**:
- Modules (rectangles)
- Calls (arrows)
- Data couples (arrows with circles)
- Control couples (arrows with diamonds)
- Loops (curved arrows)
- Decisions (diamonds)

**Deliverable**: Structure Charts for:
- CBTRN02C (Transaction Posting)
- CBACT04C (Interest Calculation)
- CBSTM03A (Statement Generation)
- COACTUPC (Account Update)
- COCRDUPC (Card Update)

---

### 9. Data Source Analysis
**Task**: Identify and document all data sources

**Internal Data Sources**:
- **VSAM Files**:
  - USRSEC (User Security)
  - ACCTFILE (Account Master)
  - CARDDAT (Card Master)
  - CUSTDAT (Customer Master)
  - TRANSACT (Transaction Master)
  - CARDXREF (Cross Reference)
  - Reference files (TRANCATG, TRANTYPE, DISCGRP, TCATBALF)

- **DB2 Tables** (Optional Module):
  - Transaction Type table
  - Authorization Log table

- **IMS Databases** (Optional Module):
  - Customer Authorization database

**External Data Sources**:
- Daily transaction file (DALYTRAN)
- External system feeds (via MQ)
- FTP file transfers

**For Each Data Source, Document**:
- Source name and type
- Data format
- Update frequency
- Data volume
- Retention period
- Access method
- Security requirements
- Data quality rules
- Source system (if external)

**Deliverable**: Data Source Catalog with:
- Source inventory
- Data lineage
- Source-to-target mapping
- Data quality rules
- Access patterns

---

### 10. Interface Specifications
**Task**: Document all system interfaces

**User Interfaces**:
- **BMS Screens**:
  - Screen layouts
  - Field definitions
  - Navigation flows
  - Validation rules
  - Error messages

**Program Interfaces**:
- **CICS Program Calls**:
  - XCTL interfaces
  - LINK interfaces
  - COMMAREA structures
  - Return codes

**File Interfaces**:
- **VSAM I/O**:
  - File access methods
  - Record formats
  - Key structures
  - Status codes

**Database Interfaces** (Optional):
- **DB2 SQL**:
  - Query patterns
  - Insert/Update/Delete operations
  - Cursor processing
  - Error handling

**Message Interfaces** (Optional):
- **MQ Messages**:
  - Message formats
  - Queue names
  - Request/Response patterns
  - Error queues

**Deliverable**: Interface Specification Document with:
- Interface catalog
- Message formats
- Protocol specifications
- Error handling

---

### 11. Business Process Models (BPMN)
**Task**: Create BPMN diagrams for end-to-end business processes

**Key Business Processes**:

**1. Customer Onboarding**:
- Create customer record
- Open account
- Issue card
- Set up online access

**2. Daily Transaction Processing**:
- Receive daily transactions
- Validate transactions
- Post to accounts
- Update balances
- Generate rejects
- Create reports

**3. Monthly Statement Cycle**:
- Calculate interest
- Generate statements
- Distribute statements
- Update account status

**4. Card Authorization**:
- Receive authorization request
- Validate card and account
- Check limits
- Approve/Decline
- Log transaction

**5. Bill Payment**:
- Receive payment
- Validate account
- Apply payment
- Update balance
- Generate receipt

**For Each Process, Document**:
- Start events
- Activities (tasks)
- Gateways (decisions)
- End events
- Swim lanes (roles)
- Data objects
- Message flows
- Exception handling

**Deliverable**: BPMN Diagrams showing:
- End-to-end processes
- Role responsibilities
- Decision points
- Exception paths
- Integration points

---

### 12. Dependency Analysis
**Task**: Comprehensive dependency mapping

**Program Dependencies**:
- **Call Dependencies**:
  - Which programs call which
  - XCTL relationships
  - LINK relationships
  - Subroutine calls

- **Data Dependencies**:
  - Shared files
  - Shared copybooks
  - Common data areas
  - Database tables

- **Temporal Dependencies**:
  - Job execution sequence
  - File availability requirements
  - Batch window constraints

**Module Dependencies**:
- **Copybook Dependencies**:
  - Which programs use which copybooks
  - Nested copybook includes
  - Version dependencies

- **Utility Dependencies**:
  - Date utilities
  - String utilities
  - Validation utilities

**External Dependencies**:
- **System Dependencies**:
  - CICS version
  - COBOL compiler version
  - VSAM version
  - DB2 version (optional)
  - IMS version (optional)
  - MQ version (optional)

- **Data Dependencies**:
  - External file feeds
  - Reference data sources
  - Integration endpoints

**Deliverable**: Dependency Matrix with:
- Program-to-program dependencies
- Program-to-file dependencies
- Program-to-copybook dependencies
- Temporal dependencies
- External dependencies
- Impact analysis matrix

---

### 13. Control Flow Analysis
**Task**: Analyze program control flow

**For Each Complex Program, Document**:

**Control Structures**:
- Sequential processing
- Conditional branches (IF-THEN-ELSE)
- Case statements (EVALUATE)
- Loops (PERFORM UNTIL, PERFORM VARYING)
- Nested structures

**Entry Points**:
- Main entry point
- Alternative entry points
- Transaction restart points

**Exit Points**:
- Normal termination
- Error exits
- XCTL to other programs
- RETURN to CICS

**Error Handling**:
- File status checking
- CICS response code checking
- Exception handling
- Rollback logic
- Recovery procedures

**Deliverable**: Control Flow Diagrams showing:
- Flowcharts for complex logic
- Decision trees
- Loop structures
- Error paths
- Recovery flows

---

### 14. Data Transformation Analysis
**Task**: Document data transformations

**Transformation Types**:

**Format Conversions**:
- EBCDIC to ASCII
- Packed decimal (COMP-3) to display
- Binary (COMP) to decimal
- Date format conversions

**Data Calculations**:
- Interest calculations
- Balance calculations
- Fee calculations
- Tax calculations
- Totals and subtotals

**Data Aggregations**:
- Transaction summaries
- Account totals
- Category balances
- Report aggregations

**Data Validations**:
- Format validation
- Range validation
- Cross-field validation
- Referential integrity checks

**For Each Transformation, Document**:
- Input data
- Transformation logic
- Output data
- Business rules
- Error conditions
- Performance considerations

**Deliverable**: Transformation Specification with:
- Transformation catalog
- Calculation formulas
- Validation rules
- Conversion tables
- Test cases

---

### 15. Transaction Flow Analysis
**Task**: Trace complete transaction flows

**For Each Transaction Type, Document**:

**Online Transaction Flow**:
```
User Input → Screen Validation → Program Logic → File I/O → 
Database Update → Response Generation → Screen Display
```

**Batch Transaction Flow**:
```
Input File → Read → Validate → Transform → Update Master → 
Write Output → Generate Report → Archive
```

**Transaction Attributes**:
- Transaction ID
- Transaction type
- Input sources
- Processing steps
- Output destinations
- Error handling
- Rollback procedures
- Audit trail

**Performance Characteristics**:
- Average response time
- Peak volume
- Resource usage
- Bottlenecks

**Deliverable**: Transaction Flow Documentation with:
- Flow diagrams
- Step-by-step processing
- Data access patterns
- Performance metrics
- Error scenarios

---

## Expected Deliverables

### 1. Business Logic Documentation
- Business rule catalog (Excel/Database)
- Decision tables (Structured format)
- Business process descriptions (Word/Markdown)
- Validation matrix (Excel)

### 2. Sequence Diagrams
- UML sequence diagrams (PlantUML/Draw.io)
- One diagram per major transaction
- Separate diagrams for batch processes
- Error flow diagrams

### 3. Data Flow Diagrams
- Context diagram (Level 0)
- System overview (Level 1)
- Detailed processes (Level 2)
- Data dictionary

### 4. Process Specifications
- Process hierarchy (Tree structure)
- P-Specs for each process (Structured format)
- Mini-specs for primitive processes

### 5. Data Dictionary
- Element definitions (Database/Excel)
- Structure definitions (Copybook format)
- Cross-reference matrix
- Data lineage diagrams

### 6. State Transition Diagrams
- State diagrams for key entities (UML)
- Transition tables
- Business rules for state changes

### 7. Entity-Relationship Diagrams
- Logical ERD (Crow's foot notation)
- Physical ERD (with data types)
- Relationship matrix

### 8. Structure Charts
- Program structure charts (Hierarchical)
- Module specifications
- Coupling/cohesion analysis

### 9. Data Source Catalog
- Source inventory (Excel/Database)
- Data lineage diagrams
- Source-to-target mapping
- Data quality rules

### 10. Interface Specifications
- Screen layouts (BMS format)
- API specifications (if applicable)
- Message formats (Copybook/JSON)
- Protocol documentation

### 11. BPMN Diagrams
- End-to-end process flows (BPMN 2.0)
- Swim lane diagrams
- Exception handling flows

### 12. Dependency Matrix
- Program dependencies (Matrix)
- Data dependencies (Graph)
- Temporal dependencies (Timeline)
- Impact analysis (Matrix)

### 13. Control Flow Diagrams
- Flowcharts (Standard notation)
- Decision trees
- Error handling flows

### 14. Transformation Specifications
- Transformation catalog (Excel)
- Calculation formulas (Documented)
- Validation rules (Structured)
- Test cases

### 15. Transaction Flow Documentation
- Flow diagrams (Swimlane)
- Processing steps (Detailed)
- Performance metrics (Measured)

---

## Analysis Guidelines

### Documentation Standards

**Diagram Standards**:
- Use UML 2.0 notation for sequence diagrams
- Use Gane-Sarson notation for DFDs
- Use BPMN 2.0 for business processes
- Use Crow's foot notation for ERDs
- Use standard flowchart symbols

**Naming Conventions**:
- Use consistent naming across all diagrams
- Match mainframe naming (program names, file names)
- Use business terminology for processes
- Document all abbreviations

**Level of Detail**:
- Context diagrams: High-level overview
- Level 1 diagrams: Major processes
- Level 2 diagrams: Detailed sub-processes
- Sequence diagrams: Method-level detail
- Structure charts: Module-level detail

### Analysis Approach

**Phase 1: Information Gathering**
1. Review discovery analysis documents
2. Analyze source code
3. Review copybooks and JCL
4. Interview subject matter experts
5. Review existing documentation

**Phase 2: Business Logic Analysis**
1. Extract business rules from code
2. Document decision logic
3. Create decision tables
4. Validate with business users

**Phase 3: Process Modeling**
1. Create context diagrams
2. Decompose into Level 1 processes
3. Detail Level 2 processes
4. Create sequence diagrams
5. Model state transitions

**Phase 4: Data Modeling**
1. Create data dictionary
2. Model entity relationships
3. Document data flows
4. Map data sources
5. Define transformations

**Phase 5: Design Documentation**
1. Create structure charts
2. Document interfaces
3. Specify modules
4. Define dependencies
5. Document control flows

**Phase 6: Validation**
1. Review with technical team
2. Validate with business users
3. Cross-check consistency
4. Update documentation
5. Obtain sign-off

---

## Tools and Techniques

### Recommended Tools

**Diagramming**:
- PlantUML (Sequence diagrams, State diagrams)
- Draw.io / Lucidchart (DFDs, ERDs, BPMN)
- Microsoft Visio (All diagram types)
- Enterprise Architect (Complete modeling)

**Documentation**:
- Markdown (Text documentation)
- Microsoft Word (Formal documents)
- Confluence (Wiki-style documentation)
- SharePoint (Document management)

**Analysis**:
- Excel (Matrices, catalogs)
- Database (Data dictionary)
- CASE tools (Integrated modeling)

### Analysis Techniques

**Code Analysis**:
- Static code analysis
- Control flow analysis
- Data flow analysis
- Dependency analysis

**Business Analysis**:
- Process decomposition
- Decision table analysis
- State transition analysis
- Use case analysis

**Data Analysis**:
- Entity-relationship modeling
- Data normalization
- Data lineage tracing
- Impact analysis

---

## Success Criteria

✅ **Complete Business Logic Documentation**
- All business rules identified and documented
- All decision logic captured
- All calculations specified
- All validations defined

✅ **Comprehensive Process Models**
- All major processes modeled
- All sequence diagrams created
- All data flows documented
- All state transitions defined

✅ **Detailed Data Models**
- Complete data dictionary
- Accurate ERD
- All data sources identified
- All transformations specified

✅ **Clear Design Documentation**
- Structure charts for complex programs
- All interfaces specified
- All dependencies mapped
- All control flows documented

✅ **Validated and Approved**
- Technical review complete
- Business validation done
- Consistency verified
- Sign-off obtained

---

## Notes

- Focus on accuracy and completeness
- Maintain consistency across all diagrams
- Use standard notations
- Document assumptions
- Highlight areas requiring clarification
- Consider both current state and target state
- Maintain traceability between artifacts
- Version control all documentation

---

**End of SA/SD Analysis Prompt**

