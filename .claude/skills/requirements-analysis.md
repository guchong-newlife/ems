# 需求分析 Skill

## Purpose
Guide structured requirements analysis for enterprise management system features. When invoked, systematically elicit, document, and validate requirements following industry-standard practices.

## When to Use
- User requests a new feature or module
- User says "analyze requirements", "需求分析", "gather requirements"
- Before starting any significant feature development
- When clarifying scope and acceptance criteria

## Process

### 1. Stakeholder & Context Identification
- Identify user roles (HR, Manager, Admin, Employee)
- Define system boundaries and integrations
- Document existing pain points or manual processes

### 2. Requirement Elicitation
Use the following structured questions:
- **What**: What is the feature? What problem does it solve?
- **Who**: Which user roles need this? Who benefits?
- **Why**: What is the business value? What happens without it?
- **When**: Timeline priority (P0=Must have, P1=Should have, P2=Nice to have)
- **Constraints**: Performance, security, compliance, data volume

### 3. User Story Format
```
As a [role]
I want [feature/action]
So that [benefit/value]

Acceptance Criteria:
- [ ] Criterion 1
- [ ] Criterion 2
- [ ] Edge cases considered
```

### 4. Functional Requirements Document Template
```markdown
# Feature: [Feature Name]
**Priority**: P0/P1/P2
**Sprint**: [Sprint Number]
**Status**: Draft / Review / Approved

## Overview
[Brief description]

## User Stories
[List of user stories with acceptance criteria]

## Data Requirements
- Required fields: [list]
- Validation rules: [list]
- Data sources: [list]

## UI/UX Requirements
- Page/component location
- Key interactions
- States: loading, empty, error, edge cases

## API Requirements
- New endpoints needed
- Modified endpoints
- Response format

## Non-Functional Requirements
- Expected response time: < [X]ms
- Concurrent users: [X]
- Data volume: [X] records
- Security: [authentication, authorization, data masking]
- Audit: [logging requirements]

## Dependencies
- [ ] Backend API ready
- [ ] Database schema ready
- [ ] UI design approved

## Test Scenarios
1. Happy path: [description]
2. Validation errors: [description]
3. Edge cases: [description]
4. Performance: [description]
```

### 5. Output
Always deliver:
1. Prioritized user story list
2. Functional requirements document
3. List of clarifying questions (if any)
4. Risk assessment and mitigation suggestions
