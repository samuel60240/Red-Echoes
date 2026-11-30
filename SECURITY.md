# Security Policy

## Supported versions

Red Echoes is a university project under development. Security fixes
are applied only to the latest version on the `main` branch.

| Version  | Supported  |
|----------|------------|
| `main`   | ✅         |
| others   | ❌         |

## Reporting a vulnerability

**Do not open a public issue** for security problems.

You can report a problem in two ways:

1. **Recommended:** use the *Report a vulnerability* button in the repository's
   **Security** tab. The report stays private and is visible
   only to the maintainers.
2. Alternatively, write to the email address shown on the GitHub profile
   of the project maintainer.

If possible, include:
- a description of the problem and the files involved
- steps to reproduce it
- the possible impact and, optionally, a proposed fix

We will try to respond within 7 days. Since this is an exam project,
response times may vary during exam sessions.

## Scope

In scope:
- the project's Python scripts (including those run in Blender)
- the files and assets distributed in the repository

Out of scope:
- vulnerabilities in Blender, Python or other external dependencies
  (these should be reported to the respective projects)
- problems that require physical or administrative access to the machine

## Good practices for contributors

- Do not commit passwords, tokens, API keys or personal data.
- Configure Git with your GitHub *noreply* address
  (Settings → Emails → *Keep my email addresses private*) so that your
  email is not exposed in commits.
- Open third-party `.blend` files with automatic script execution
  disabled (Blender: *Preferences → Save & Load → Auto Run Python Scripts*).
- Use reviewed Pull Requests before merging changes into `main`.
