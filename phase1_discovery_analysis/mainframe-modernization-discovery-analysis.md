# Mainframe Modernization Discovery & Analysis Prompt

## Objective
Perform comprehensive discovery and analysis of the CardDemo mainframe application to understand its architecture, components, dependencies, and data flows for modernization planning.

## Analysis Scope

### 1. Program Inventory Discovery
**Task**: Identify and catalog all COBOL programs
- Search for all `.cbl` and `.cob` files in the repository
- Create an inventory list with:
  - Program name
  - File path
  - File size
  - Last modified date
  - Program type (online/batch/utility)

### 2. Program Purpose Analysis
**Task**: Document the purpose and functionality of each program
- Extract program descriptions from comments
- Identify program category:
  - Online transaction programs (CICS)
  - Batch processing programs
  - Utility programs
  - Subroutines/called programs
- Map programs to business functions:
  - Account management
  - Card management
  - Transaction processing
  - User administration
  - Reporting
  - Authorization processing
  - Bill payment

### 3. Copybook Discovery
**Task**: Identify all copybook files (.cpy)
- List all copybook files with:
  - Copybook name
  - File path
  - Purpose (data structure definition)
  - Record layout type (customer, account, card, transaction, etc.)
- Identify copybook usage:
  - Which programs use which copybooks
  - Data structure dependencies

### 4. JCL File Discovery
**Task**: Catalog all JCL files
- List all JCL files with:
  - Job name
  - File path
  - Job purpose
  - Job category (setup, data load, batch processing, maintenance)
- Identify job execution sequence
- Document job dependencies

### 5. Data Definition Discovery
**Task**: Identify all data definitions and schemas
- VSAM file definitions:
  - KSDS (Key-Sequenced Data Sets)
  - ESDS (Entry-Sequenced Data Sets)
  - RRDS (Relative Record Data Sets)
  - AIX (Alternate Index) definitions
- DB2 schemas and tables (optional module)
- IMS database definitions (optional module)
- MQ queue definitions (optional module)
- GDG (Generation Data Group) definitions

### 6. Input/Output File Analysis
**Task**: Map all input and output files for each program
- For each program, identify:
  - Input files (VSAM, sequential, DB2 tables, IMS segments, MQ queues)
  - Output files (VSAM, sequential, DB2 tables, reports, MQ messages)
  - File access patterns (read, write, update, delete)
  - Transaction files
  - Master files
  - Reference files

### 7. Program Dependencies
**Task**: Analyze program-to-program relationships
- CALL statements (which programs call which)
- LINK/XCTL statements (CICS program control)
- Subroutine relationships
- Shared copybook usage
- Common data file access

### 8. Transaction Mapping
**Task**: Map CICS transactions to programs and screens
- Transaction ID
- Associated program
- BMS mapset
- Screen flow
- User role (admin/user)
- Business function

### 9. Data Flow Analysis
**Task**: Document data flows through the system
- Online transaction data flow
- Batch processing data flow
- Data transformation points
- Integration points (MQ, DB2, IMS)

### 10. Technology Stack Inventory
**Task**: Catalog all technologies used
- Core technologies:
  - COBOL version/dialect
  - CICS version
  - VSAM
  - JCL
  - BMS (Basic Mapping Support)
  - Assembler programs
- Optional technologies:
  - DB2
  - IMS DB
  - MQ
  - Utilities (SORT, IDCAMS, IEBGENER, etc.)

## Deliverables

### Expected Outputs
1. **Program Inventory Report**
   - Complete list of all programs with metadata
   - Program categorization and classification

2. **Copybook Catalog**
   - List of all copybooks with usage matrix
   - Data structure documentation

3. **JCL Job Catalog**
   - Complete JCL inventory
   - Job dependency diagram
   - Execution sequence documentation

4. **Data Asset Inventory**
   - VSAM file catalog
   - DB2 table catalog (if applicable)
   - IMS database catalog (if applicable)
   - Data file relationships

5. **Input/Output Matrix**
   - Program-to-file mapping
   - File access patterns
   - Data lineage documentation

6. **Dependency Map**
   - Program call hierarchy
   - Copybook usage matrix
   - Shared resource dependencies

7. **Transaction Flow Diagram**
   - CICS transaction map
   - Screen flow documentation
   - User journey mapping

8. **Architecture Overview**
   - Component diagram
   - Technology stack summary
   - Integration points

## Analysis Guidelines

### Search Patterns
- COBOL programs: `**/*.cbl`, `**/*.cob`, `**/*.CBL`, `**/*.COB`
- Copybooks: `**/*.cpy`, `**/*.CPY`, `**/*.copy`, `**/*.COPY`
- JCL files: `**/*.jcl`, `**/*.JCL`, `**/*.proc`, `**/*.PROC`
- BMS maps: `**/*.bms`, `**/*.BMS`
- Assembler: `**/*.asm`, `**/*.ASM`

### Key Directories to Analyze
- `/app/cbl/` - COBOL programs
- `/app/cpy/` - Copybooks
- `/app/jcl/` - JCL jobs
- `/app/bms/` - BMS mapsets
- `/app/asm/` - Assembler programs
- `/data/` - Sample data files

### Documentation References
- README.md - Application overview and inventory
- Application Inventory tables (Online and Batch components)
- Optional module documentation

## Analysis Approach

### Phase 1: Discovery
1. Scan repository structure
2. Identify all source files
3. Catalog by type and location
4. Extract basic metadata

### Phase 2: Classification
1. Categorize programs by function
2. Group related components
3. Identify optional vs. core modules
4. Map to business capabilities

### Phase 3: Dependency Analysis
1. Parse COBOL source for CALL/LINK statements
2. Identify copybook COPY statements
3. Analyze JCL job steps and DD statements
4. Map file I/O operations

### Phase 4: Documentation
1. Generate inventory reports
2. Create dependency diagrams
3. Document data flows
4. Produce architecture overview

### Phase 5: Insights & Recommendations
1. Identify modernization candidates
2. Highlight complexity areas
3. Suggest refactoring opportunities
4. Recommend migration strategies

## Success Criteria
- Complete inventory of all programs, copybooks, and JCL files
- Clear understanding of program purposes and business functions
- Documented dependencies and relationships
- Mapped data flows and file usage
- Foundation for modernization planning and decision-making

## Notes
- Focus on accuracy and completeness
- Document assumptions and limitations
- Highlight areas requiring manual review
- Consider both core and optional modules
- Maintain traceability to source files
