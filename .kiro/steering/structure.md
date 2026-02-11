# Project Structure

## Root Layout
```
├── 0_prompt_template/     # AI prompt templates for transformation workflow
├── 1_discovery_analysis/  # Phase 1: Legacy system analysis
├── 2_sa_sd/               # Phase 2: Functional specifications (SA/SD)
├── 3_verify_sa_sd/        # Phase 3: Specification verification reports
├── 4_transform_code/      # Phase 4: Modern implementation
├── app/                   # Original COBOL/CICS source code
├── diagrams/              # Architecture and flow diagrams
├── scripts/               # Build and deployment scripts
└── .kiro/specs/           # Kiro feature specifications
```

## Legacy Source (app/)
```
app/
├── bms/          # BMS screen maps (.bms)
├── cbl/          # COBOL programs (.cbl)
├── cpy/          # COBOL copybooks (.cpy)
├── cpy-bms/      # BMS-generated copybooks
├── csd/          # CICS CSD definitions
├── jcl/          # JCL batch jobs
├── data/         # Sample data (ASCII/EBCDIC)
└── proc/         # JCL procedures
```

## Modern Implementation (4_transform_code/)
```
4_transform_code/
├── backend/
│   └── src/main/java/com/carddemo/
│       ├── controller/    # REST controllers
│       ├── service/       # Business logic
│       ├── repository/    # Data access
│       ├── entity/        # JPA entities
│       ├── dto/           # Data transfer objects
│       ├── config/        # Configuration classes
│       └── security/      # Auth/JWT handling
├── frontend/
│   └── src/
│       ├── api/           # API client modules
│       ├── components/    # Vue components
│       ├── composables/   # Composition functions
│       ├── router/        # Vue Router config
│       ├── stores/        # Pinia stores
│       ├── types/         # TypeScript types
│       ├── utils/         # Utilities
│       └── views/         # Page components
├── aws/                   # CloudFormation templates
└── docs/                  # Documentation
```

## Specification Documents (2_sa_sd/)
- Named by transaction code: `XX-YYYY-online-function-spec.md`
- Example: `01-CC00-online-function-spec.md` (Login)
- Contains: Requirements, flow diagrams, I/O specs, error handling

## COBOL Program Naming
- `CO*`: CICS online programs
- `CB*`: Batch programs
- `CS*`: Shared utility programs
- `CV*`: VSAM file record copybooks
