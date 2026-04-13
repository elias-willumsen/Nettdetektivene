# Contributing Guidelines

This document outlines the development practices followed by the project team to ensure consistent collaboration, code quality, and repository structure.

---

## Commit Messages

All commits must follow the **Conventional Commits** specification.

Reference: [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

**Format**

```
<type>(optional scope): <short description>
```

**Examples**

```
feat(auth): implement login page
fix(api): handle null response from user service
docs(readme): update installation instructions
refactor(auth): simplify token validation logic
```

**Common types**

| Type | Purpose |
|-----|--------|
| feat | Introduces a new feature |
| fix | Fixes a bug |
| docs | Documentation changes |
| style | Formatting or linting changes |
| refactor | Code restructuring without functional changes |
| test | Adds or updates tests |
| chore | Maintenance tasks |

---

## Branch Naming

Keep branch names short and descriptive.

```
<issue-number>-<type>-<short-description>
```

**Examples**

```
88-refactor-replace-no-op-auth-audit-service
95-feat-universal-design-principles
74-feat-analytics-logic
```

- Create **one branch per feature or bug fix**
- **Direct commits to `main` are not allowed**

---

## Pull Requests

All changes must be introduced through **Pull Requests (PRs)**.

**Requirements**

- No direct pushes to `main`
- Each PR must be **reviewed and approved by at least one other developer**
- **CI checks must pass** before merging

**Before requesting review**

Ensure that:

- The project builds successfully
- Tests pass
- Commit messages follow the Conventional Commits format

---

## Pull Request Title Format

Pull request titles should follow the **same format as commit messages**.

**Format**

```
<type>(optional scope): <short description>
```

**Examples**

```
feat(auth): implement login page
fix(api): handle null response from user service
refactor(user): simplify service layer logic
docs(readme): update setup instructions
```

---

## Linking Issues

Issues can be automatically closed by referencing them in the PR description.

Example:

```
Closes #12
Fixes #34
Resolves #56
```

Reference: [Linking a pull request to an issue](https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/linking-a-pull-request-to-an-issue)

---

## Code Review

Reviewers should pull the branch locally before approving the PR.

Example:

```
git fetch origin
git checkout <branch-name>
```

Reviewers should verify:

- Code readability and maintainability
- Correct functionality
- Consistency with project architecture

---

## Continuous Integration

Continuous Integration is handled through **GitHub Actions**.

When a Pull Request is opened:

- The project is built
- Backend tests are executed
- Frontend build and unit tests are executed
- Cypress end-to-end tests are executed
- Docker images are built

Results are visible directly in the Pull Request.

When a PR is merged into `main`, the workflow runs again and may trigger deployment depending on configuration.

---

## Branch Protection

The `main` branch should be protected to ensure all changes follow the review workflow.

Recommended protection rules:

- Direct pushes to `main` are **disabled**
- Pull requests are **required before merging**
- At least **one approval** is required
- **CI checks must pass** before merging

---
