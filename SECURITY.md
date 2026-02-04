# Security Policy

## Reporting a Vulnerability

We take the security of this project seriously. If you discover a security vulnerability, please follow these steps:

### How to Report

1. **Do NOT** create a public GitHub issue for security vulnerabilities
2. Use GitHub's private vulnerability reporting feature:
   - Go to the Security tab
   - Click "Report a vulnerability"
   - Fill in the details
3. Include as much information as possible:
   - Type of vulnerability
   - Steps to reproduce
   - Potential impact
   - Suggested fix (if any)

### What to Expect

- **Acknowledgment**: We will acknowledge receipt of your vulnerability report within 48 hours
- **Communication**: We will keep you informed about the progress of the fix
- **Credit**: We will credit you in the security advisory (unless you prefer to remain anonymous)
- **Timeline**: We aim to release a fix within 30 days for critical vulnerabilities

## Supported Versions

We currently support the following versions with security updates:

| Version | Supported          |
| ------- | ------------------ |
| Latest  | :white_check_mark: |
| < 1.0   | :x:                |

## Security Best Practices

When contributing to this project:

1. **Never commit secrets**: Don't commit passwords, API keys, or tokens
2. **Validate input**: Always validate and sanitize user input
3. **Use dependencies wisely**: Keep dependencies up to date and review them regularly
4. **Follow secure coding practices**: Use parameterized queries, escape output, etc.
5. **Enable security features**: Use HTTPS, secure cookies, etc.

## Automated Security Scanning

This project uses several automated security tools:

- **Dependabot**: Automated dependency updates and security alerts
- **CodeQL**: Static code analysis for security vulnerabilities
- **Dependency Review**: Reviews dependency changes in pull requests

## Security-Related Configuration

- All secrets should be stored in GitHub Secrets
- Workflows have minimum necessary permissions
- Branch protection rules require review before merge
