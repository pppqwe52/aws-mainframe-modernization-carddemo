# CardDemo Modernization Project

## Overview
This project transforms a legacy COBOL/CICS mainframe credit card management system (CardDemo) into a modern cloud-native web application.

## Business Domain
- Credit card account management
- Transaction processing and reporting
- User authentication and authorization
- Customer and card data management
- Billing and payment processing

## Key Features
- User login with role-based access (Admin/Regular users)
- Account viewing and updates
- Credit card listing, search, and updates
- Transaction listing, search, and creation
- Transaction reports
- User management (Admin only)
- Bill payment processing

## Project Phases
1. **Discovery Analysis** (`1_discovery_analysis/`): Program inventory, database schema, integration interfaces
2. **SA/SD Specs** (`2_sa_sd/`): Functional specifications for each COBOL program
3. **Verification** (`3_verify_sa_sd/`): Verification reports for specifications
4. **Transformation** (`4_transform_code/`): Modern implementation (Spring Boot + Vue 3)

## Original System
- 24 online CICS transactions
- 30 batch jobs
- VSAM files for data storage
- Optional modules: DB2, MQ, IMS integrations
