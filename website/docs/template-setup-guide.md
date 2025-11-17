---
sidebar_position: 8
---

# Template Repository Setup Guide

This guide explains how to enable and use this repository as a template for creating new repositories.

## 🎯 Enabling Template Repository

### Step 1: Enable Template Setting

1. Go to repository **Settings**
2. Scroll to the **Template repository** section
3. Check the box: ☑️ **"Template repository"**
4. Click **Save**

### Step 2: Verify Template Status

Once enabled, a **"Use this template"** button will appear on the repository homepage next to the **Code** button.

## 🚀 Using the Template

### For New Repositories

1. Click the **"Use this template"** button
2. Select **"Create a new repository"**
3. Fill in repository details:
   - Owner
   - Repository name
   - Description
   - Public/Private visibility
4. Click **"Create repository from template"**

### What Gets Copied

When you create a repository from this template, the following are included:

✅ **Included:**
- All configuration files (`.editorconfig`, `.prettierrc`, etc.)
- All GitHub workflows (`.github/workflows/`)
- Documentation structure (`docs/`)
- Issue and PR templates
- Code quality configurations
- Example files
- README structure

❌ **Not Included:**
- Git history
- Existing issues
- Existing pull requests
- GitHub Actions run history
- GitHub Pages deployment (needs reconfiguration)

## 🔧 Post-Creation Configuration

After creating a repository from this template, follow these steps:

### 1. Update Repository-Specific Files

#### README.md
```markdown
# Update badges to point to your repository
[![Build](https://github.com/YOUR_ORG/YOUR_REPO/actions/workflows/...)]

# Update repository links
[Issues](https://github.com/YOUR_ORG/YOUR_REPO/issues)
```

#### package.json (for Node.js projects)
```json
{
  "name": "your-project-name",
  "version": "1.0.0",
  "description": "Your project description",
  "repository": {
    "type": "git",
    "url": "https://github.com/YOUR_ORG/YOUR_REPO.git"
  }
}
```

#### CODEOWNERS
```
# Update with your team/organization
* @YOUR_ORG/maintainers
/.github/ @YOUR_ORG/admins
```

### 2. Configure GitHub Secrets

For certain workflows to function, add these secrets:

1. Go to **Settings** → **Secrets and variables** → **Actions**
2. Add required secrets:
   - `GH_TOKEN` - Personal access token with `repo` and `workflow` scopes (for sync workflow)
   - `CODECOV_TOKEN` - Token for code coverage reporting (optional)

### 3. Configure Branch Protection

1. Go to **Settings** → **Branches**
2. Add branch protection rule for `main`:
   - ☑️ Require pull request before merging
   - ☑️ Require status checks to pass
   - ☑️ Require conversation resolution before merging
   - ☑️ Include administrators

### 4. Enable GitHub Pages (Optional)

1. Go to **Settings** → **Pages**
2. Under **Source**, select:
   - Source: **GitHub Actions**
3. The `pages.yml` workflow will automatically deploy documentation

### 5. Configure Dependabot (Optional)

Dependabot is already configured in `.github/dependabot.yml`. To customize:

1. Edit `.github/dependabot.yml`
2. Modify update schedules
3. Add/remove package ecosystems
4. Adjust pull request limits

### 6. Customize Workflows

Review and customize workflows based on your project:

#### For Node.js Projects Only:
- Keep: `node-ci.yml`
- Remove: `python-ci.yml`, `java-ci.yml` (if not needed)

#### For Python Projects Only:
- Keep: `python-ci.yml`
- Remove: `node-ci.yml`, `java-ci.yml` (if not needed)

#### For Java Projects Only:
- Keep: `java-ci.yml`
- Remove: `node-ci.yml`, `python-ci.yml` (if not needed)

#### For Multi-Language Projects:
- Keep all relevant workflows
- Each workflow has conditional checks to run only when relevant files exist

### 7. Remove Sync Workflow (for non-template repos)

If this is not a template repository, you can remove:
- `.github/workflows/sync.yml`
- `scripts/sync_all.sh`
- `docs/sync-configuration.md`

## 📝 Customization Checklist

After creating from template, complete this checklist:

- [ ] Update repository name and description
- [ ] Update README.md badges and links
- [ ] Update CODEOWNERS file
- [ ] Update package.json (if Node.js project)
- [ ] Update pom.xml or build.gradle (if Java project)
- [ ] Add required GitHub secrets
- [ ] Configure branch protection rules
- [ ] Enable GitHub Pages (if needed)
- [ ] Review and customize workflows
- [ ] Remove example files in `examples/`
- [ ] Remove/update documentation as needed
- [ ] Test CI/CD by pushing a commit

## 🎨 Repository Customization Examples

### Minimal Node.js API Project

Keep only:
- `.github/workflows/node-ci.yml`
- `.github/workflows/codeql.yml`
- `.github/dependabot.yml`
- `.eslintrc.json`
- `.prettierrc`
- `.editorconfig`
- `README.md`

Remove:
- Python and Java related files
- Example files
- Sync workflow

### Full-Stack Project

Keep all workflows and configurations, customize:
- Add frontend-specific workflows
- Add backend-specific workflows
- Configure multi-stage Docker builds
- Set up environment-specific deployments

### Documentation-Only Project

Keep only:
- `.github/workflows/pages.yml`
- `docs/` directory
- `README.md`
- `.editorconfig`

Remove:
- All language-specific workflows
- Code quality tools
- Example files

## 🔍 Verification Steps

After setup, verify everything works:

### 1. Check Workflows
```bash
# Push a commit to trigger workflows
git commit --allow-empty -m "test: verify CI/CD"
git push
```

### 2. Verify Actions
- Go to **Actions** tab
- Check that workflows are running
- Verify status checks

### 3. Test Templates
- Create a test issue using templates
- Create a test PR using templates
- Verify templates render correctly

### 4. Check Dependabot
- Go to **Insights** → **Dependency graph** → **Dependabot**
- Verify Dependabot is enabled
- Check for any security alerts

## 🆘 Troubleshooting

### Workflows Not Running

**Problem**: GitHub Actions workflows don't trigger

**Solutions**:
1. Check workflow syntax: `yamllint .github/workflows/*.yml`
2. Verify branch name matches trigger condition
3. Check if Actions are enabled: **Settings** → **Actions** → **General**

### Missing Secrets

**Problem**: Workflow fails with authentication errors

**Solutions**:
1. Add required secrets in repository settings
2. Verify secret names match workflow references
3. Check token permissions and expiration

### Branch Protection Conflicts

**Problem**: Cannot push to main branch

**Solutions**:
1. Create a feature branch
2. Open a pull request
3. Merge after review and checks pass

## 📚 Additional Resources

- [GitHub Templates Documentation](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-template-repository)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Branch Protection Rules](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/defining-the-mergeability-of-pull-requests/about-protected-branches)
- [Dependabot Configuration](https://docs.github.com/en/code-security/dependabot/dependabot-version-updates/configuration-options-for-the-dependabot.yml-file)

## 💡 Best Practices

1. **Start Simple**: Don't enable all features at once
2. **Test Thoroughly**: Test workflows before using in production
3. **Document Changes**: Update README when customizing
4. **Version Control**: Tag stable versions
5. **Stay Updated**: Regularly sync with template repository
6. **Monitor**: Watch Actions runs for failures
7. **Review**: Regularly review and update configurations

---

For questions or issues with template setup, please [open an issue](https://github.com/Citi-Rippler/starter-template/issues).
