# GitHub Actions Workflows Documentation

This repository uses GitHub Actions for automation and continuous integration. This document explains each workflow and how to configure them.

## 📋 Available Workflows

### 1. CI Workflow (`ci.yml`)

**Purpose**: Continuous Integration for code validation

**Triggers**:
- Push to `main` branch
- Pull requests to `main` branch
- Manual workflow dispatch

**What it does**:
- Checks out the repository
- Verifies repository structure
- Validates that essential files exist (README.md, LICENSE)
- Can be extended to run tests, linting, and builds

**Configuration**:
Add your project-specific checks (tests, builds, linting) in the "Run basic checks" step.

### 2. CodeQL Analysis (`codeql.yml`)

**Purpose**: Automated security code scanning

**Triggers**:
- Push to `main` branch
- Pull requests to `main` branch
- Weekly on Sundays at midnight
- Manual workflow dispatch

**What it does**:
- Scans code for security vulnerabilities
- Supports multiple languages (C++, C#, Go, Java, JavaScript, Python, Ruby, Swift)
- Reports findings to the Security tab

**Configuration**:
Update the `matrix.language` array when you add source code. For example:
```yaml
matrix:
  language: [ 'javascript', 'python' ]
```

### 3. Dependency Review (`dependency-review.yml`)

**Purpose**: Reviews dependency changes in pull requests

**Triggers**:
- Pull requests to `main` branch

**What it does**:
- Analyzes dependency changes
- Fails on moderate or higher severity vulnerabilities
- Posts a summary comment on the PR

**Configuration**:
Adjust `fail-on-severity` in the workflow if needed (options: low, moderate, high, critical).

**Important Note**:
This workflow requires GitHub Advanced Security for private repositories. The workflow is configured to automatically skip execution on private repositories without GHAS. For public repositories, it will run automatically. To enable on private repositories, you need to:
1. Enable GitHub Advanced Security in repository settings
2. Enable Dependency graph
3. The workflow will then run automatically

### 4. Dependabot (`dependabot.yml`)

**Purpose**: Automated dependency updates

**What it does**:
- Currently monitors GitHub Actions for updates
- Can be configured for npm, pip, Maven, Gradle, Go, Ruby, and more
- Opens PRs weekly for dependency updates

**Configuration**:
Uncomment the relevant package ecosystem sections in `.github/dependabot.yml` based on your project:
- For Node.js projects: uncomment the `npm` section
- For Python projects: uncomment the `pip` section
- For Java projects: uncomment the `maven` or `gradle` section
- And so on...

### 5. Auto Label PR (`label.yml`)

**Purpose**: Automatically labels PRs based on changed files

**Triggers**:
- PR opened, synchronized, or reopened

**What it does**:
- Labels PRs based on file patterns defined in `.github/labeler.yml`

**Configuration**:
Edit `.github/labeler.yml` to add custom labels and file patterns. The configuration uses the v5 format:
```yaml
my-label:
  - changed-files:
    - any-glob-to-any-file: 'src/my-folder/**/*'
```

For multiple patterns under the same label:
```yaml
my-label:
  - changed-files:
    - any-glob-to-any-file:
      - 'src/**/*'
      - 'lib/**/*'
```

### 6. Greetings (`greetings.yml`)

**Purpose**: Welcomes first-time contributors

**Triggers**:
- First issue opened by a contributor
- First PR opened by a contributor

**What it does**:
- Posts a friendly welcome message
- Helps new contributors feel welcome

**Configuration**:
Customize the welcome messages in the workflow file.

### 7. Stale Management (`stale.yml`)

**Purpose**: Manages stale issues and pull requests

**Triggers**:
- Daily at midnight
- Manual workflow dispatch

**What it does**:
- Marks issues stale after 60 days of inactivity
- Marks PRs stale after 30 days of inactivity
- Closes stale items after 7 more days
- Exempts pinned, security, and bug issues

**Configuration**:
Adjust timing and exemption labels in the workflow file.

### 8. Release (`release.yml`)

**Purpose**: Creates GitHub releases with automated release notes

**Triggers**:
- Push of version tags (e.g., `v1.0.0`)
- Manual workflow dispatch

**What it does**:
- Generates release notes from commit messages
- Creates a GitHub release
- Compares with previous tag to generate changelog

**Usage**:
```bash
git tag v1.0.0
git push origin v1.0.0
```

## 🔒 Required Permissions

Some workflows require specific permissions which are already configured:

- **Security workflows**: `security-events: write`
- **PR comment workflows**: `pull-requests: write`
- **Issue management**: `issues: write`

## 🚀 Getting Started

### For a New Repository

1. **Add source code**: Add your application code
2. **Update CI workflow**: Add tests, builds, and linting
3. **Configure CodeQL**: Update language matrix
4. **Enable Dependabot**: Uncomment your package ecosystem
5. **Customize labels**: Update `.github/labeler.yml` for your structure

### For an Existing Repository

All workflows are ready to use immediately! They will:
- Run on your next push or PR
- Start monitoring dependencies
- Scan for security issues
- Welcome new contributors

## 📊 Monitoring Workflows

View workflow runs in:
- **Actions tab**: See all workflow runs
- **Security tab**: View CodeQL and Dependabot alerts
- **Pull Requests**: See automated checks and comments

## 🛠️ Customization

Each workflow can be customized by editing the corresponding YAML file in `.github/workflows/`. 

Common customizations:
- Change trigger branches
- Adjust timing for scheduled workflows
- Add or remove steps
- Configure notifications
- Set up deployments

## 📚 Additional Resources

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [GitHub Security Documentation](https://docs.github.com/en/code-security)
- [Dependabot Documentation](https://docs.github.com/en/code-security/dependabot)

## ❓ Troubleshooting

### Workflow not running?
- Check the trigger conditions match your branch/event
- Verify the workflow YAML is valid
- Check Actions tab for error messages

### Permission errors?
- Workflows have the minimum required permissions
- Some actions may need additional permissions added

### CodeQL not finding languages?
- Update the `matrix.language` array in `codeql.yml`
- Ensure you have supported source code

### Dependency Review failing?
- **Private repositories**: Requires GitHub Advanced Security (GHAS)
- The workflow is configured to skip automatically on private repos without GHAS
- To enable: Go to Settings → Security & analysis → Enable GitHub Advanced Security
- **Public repositories**: Should work automatically

### Auto Labeler failing?
- Ensure `.github/labeler.yml` uses the correct v5 format
- Each label should have `changed-files` with `any-glob-to-any-file` patterns
- Verify YAML syntax is valid

### "Action Required" status?
- Some workflows require permissions to post comments
- This is normal behavior and doesn't indicate a failure
- The workflow completed successfully but couldn't post a comment

## 🎯 Best Practices

1. **Keep workflows updated**: Regularly update action versions
2. **Monitor security alerts**: Review Dependabot and CodeQL findings
3. **Test workflow changes**: Use manual triggers to test before merging
4. **Use branch protection**: Require workflow checks before merging
5. **Review automated PRs**: Don't blindly merge Dependabot updates
