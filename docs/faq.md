# Frequently Asked Questions (FAQ)

## General Questions

### What is this repository?

This is a universal repository blueprint that provides standardized CI/CD pipelines, code quality tools, security scanning, and documentation structure for all organization repositories.

### Who should use this template?

- Development teams creating new projects
- Organizations wanting to standardize their repositories
- Teams looking to implement best practices quickly

### What languages are supported?

Currently supported:
- **Node.js** (JavaScript/TypeScript)
- **Python**
- **Java** (Maven and Gradle)
- **Docker** (for any containerized application)

### Can I add support for other languages?

Yes! You can:
1. Create a new workflow in `.github/workflows/`
2. Add language-specific linting/formatting configs
3. Submit a PR to share with the organization

## Setup & Configuration

### How do I use this as a template?

1. Click **"Use this template"** button on GitHub
2. Create a new repository
3. Follow the [Template Setup Guide](./template-setup-guide.md)

### What secrets do I need to configure?

Required secrets:
- `GH_TOKEN` - For sync workflow (if using)
- `CODECOV_TOKEN` - For code coverage (optional)

### How do I disable workflows I don't need?

Option 1: Delete the workflow file
Option 2: Add a condition to skip:
```yaml
if: hashFiles('**/package.json') != ''  # Only run if package.json exists
```

### How do I customize the sync workflow?

See the [Sync Configuration Guide](./sync-configuration.md) for detailed instructions.

## CI/CD & Workflows

### Why is my workflow not running?

Common reasons:
1. Workflow is disabled in repository settings
2. Branch name doesn't match trigger condition
3. File path filters exclude your changes
4. Syntax error in workflow file

**Solution**: Check Actions settings and validate YAML syntax.

### How do I trigger a workflow manually?

1. Go to **Actions** tab
2. Select the workflow
3. Click **"Run workflow"**
4. Choose branch and parameters

### Can workflows run in parallel?

Yes! Different workflows run in parallel automatically. Use `concurrency` to control parallelism:
```yaml
concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true
```

### How long do workflow runs take?

Average times:
- Node.js CI: 2-5 minutes
- Python CI: 2-4 minutes
- Java CI: 5-10 minutes
- Docker build: 3-7 minutes
- CodeQL scan: 5-15 minutes

## Code Quality

### How do I fix linting errors?

**Node.js:**
```bash
npm run lint:fix
```

**Python:**
```bash
black .  # Auto-format
flake8 . # Check remaining issues
```

**Java:**
Most IDEs have auto-format features, or use Maven/Gradle plugins.

### What's the difference between linting and formatting?

- **Linting**: Checks code quality, potential bugs, style violations
- **Formatting**: Automatically formats code (indentation, spacing, etc.)

### How do I disable a specific linting rule?

**ESLint:**
```javascript
/* eslint-disable no-console */
console.log('This is allowed');
/* eslint-enable no-console */
```

**Flake8:**
```python
# noqa: E501 (ignore line length)
```

**Checkstyle:**
Add suppression in `checkstyle.xml` or use annotations.

## Testing

### How do I run tests locally?

See the [Quick Reference](./quick-reference.md#-essential-commands) for language-specific commands.

### Why are my tests passing locally but failing in CI?

Common causes:
1. Environment differences (Node/Python/Java version)
2. Missing dependencies
3. Timezone/locale issues
4. File path differences (case sensitivity)
5. Race conditions in tests

**Solution**: Check workflow logs and ensure local environment matches CI.

### How do I add code coverage?

**Node.js:**
```json
"scripts": {
  "test": "jest --coverage"
}
```

**Python:**
```bash
pytest --cov=./ --cov-report=xml
```

**Java (Maven):**
```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
</plugin>
```

## Security

### How are security vulnerabilities detected?

Multiple layers:
1. **CodeQL**: Static analysis of source code
2. **Dependabot**: Scans dependencies for known vulnerabilities
3. **Secret scanning**: Detects committed secrets

### How do I respond to a security alert?

1. Review the alert details
2. Assess the impact
3. Update the vulnerable dependency
4. Test thoroughly
5. Deploy the fix

See [Security Policy](../.github/SECURITY.md) for more details.

### What should I do if I accidentally commit a secret?

1. **Immediately** revoke/rotate the compromised secret
2. Remove it from Git history using `git filter-branch` or BFG
3. Force push the cleaned history (coordinate with team)
4. Update the secret in all environments

### How often should I update dependencies?

- **Security updates**: Immediately
- **Minor updates**: Weekly (automated by Dependabot)
- **Major updates**: Monthly or quarterly (requires testing)

## Docker

### How do I customize the Docker build?

Edit `Dockerfile` in your repository root. The workflow automatically detects it.

### Where are Docker images stored?

By default, images are pushed to GitHub Container Registry (GHCR):
```
ghcr.io/organization/repository:tag
```

### How do I use multi-stage builds?

Example Dockerfile:
```dockerfile
# Build stage
FROM node:18 AS builder
WORKDIR /app
COPY . .
RUN npm ci && npm run build

# Production stage
FROM node:18-alpine
WORKDIR /app
COPY --from=builder /app/dist ./dist
CMD ["node", "dist/index.js"]
```

## Sync Automation

### How does the sync workflow work?

1. Detects changes in main branch
2. Clones target repositories
3. Creates a sync branch
4. Copies configured files
5. Commits and pushes changes
6. Optionally creates PR

See [Sync Configuration](./sync-configuration.md) for details.

### Can I sync to private repositories?

Yes, ensure your `GH_TOKEN` has access to private repositories.

### How do I exclude certain files from sync?

Edit `SYNC_ITEMS` array in `.github/workflows/sync.yml`:
```yaml
SYNC_ITEMS=(
  ".github/workflows/node-ci.yml"  # Only sync this file
  ".editorconfig"
)
```

### What happens if there are merge conflicts?

The sync creates a branch but doesn't auto-merge. Resolve conflicts manually in the PR.

## Documentation

### How do I deploy documentation to GitHub Pages?

1. Enable GitHub Pages in repository settings
2. Select "GitHub Actions" as source
3. Push changes to `docs/` directory
4. The `pages.yml` workflow automatically deploys

### Can I use a custom domain for documentation?

Yes! See [GitHub Pages documentation](https://docs.github.com/en/pages/configuring-a-custom-domain-for-your-github-pages-site).

### What format should documentation be in?

Markdown (`.md`) is recommended. GitHub Pages supports:
- Markdown
- HTML
- Jekyll sites

## Troubleshooting

### Workflow fails with "Resource not accessible by integration"

**Cause**: Insufficient permissions

**Solution**:
1. Go to **Settings** → **Actions** → **General**
2. Under "Workflow permissions", select "Read and write permissions"
3. Save changes

### Dependabot PRs are not being created

**Cause**: Dependabot not enabled or no dependencies to update

**Solution**:
1. Check `.github/dependabot.yml` configuration
2. Verify dependency files exist (package.json, requirements.txt, etc.)
3. Check Security → Dependabot settings

### Cannot push to main branch

**Cause**: Branch protection rules enabled

**Solution**: Create a feature branch and open a PR instead.

### Docker build fails with "context too large"

**Cause**: Including unnecessary files in build context

**Solution**: Add files/directories to `.dockerignore`.

## Best Practices

### How often should I merge from template?

- **Regular updates**: Monthly
- **Security fixes**: Immediately
- **Major changes**: Quarterly

### Should I modify workflows directly?

- **Minor changes**: Yes, customize for your needs
- **Major changes**: Consider contributing back to template
- **Breaking changes**: Test thoroughly first

### How do I stay up to date with template changes?

1. Watch the template repository
2. Check releases regularly
3. Review sync PRs carefully
4. Subscribe to repository notifications

## Contributing

### How do I contribute to this template?

1. Fork the repository
2. Make your changes
3. Test thoroughly
4. Submit a PR with clear description

See [Contribution Guide](./contribution-guide.md) for detailed instructions.

### What makes a good contribution?

- Solves a common problem
- Well documented
- Includes examples
- Tested and validated
- Follows existing patterns

### How long does PR review take?

- **Bug fixes**: 1-2 days
- **Features**: 3-7 days
- **Breaking changes**: 1-2 weeks

## Getting Help

### Where can I get help?

1. Check this FAQ
2. Review [documentation](./README.md)
3. Search [existing issues](https://github.com/Citi-Rippler/starter-template/issues)
4. Open a new issue
5. Contact maintainers

### How do I report a bug?

Use the [bug report template](../.github/ISSUE_TEMPLATE/bug_report.md) and include:
- Clear description
- Steps to reproduce
- Expected vs actual behavior
- Environment details
- Screenshots if applicable

### How do I request a feature?

Use the [feature request template](../.github/ISSUE_TEMPLATE/feature_request.md) and explain:
- The problem it solves
- Proposed solution
- Alternative approaches
- Examples or mockups

---

**Can't find your question?** [Open an issue](https://github.com/Citi-Rippler/starter-template/issues/new) with the `question` label.
