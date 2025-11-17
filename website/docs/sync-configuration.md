---
sidebar_position: 9
---

# Sync Configuration

This document explains how to configure and use the repository sync functionality.

## Overview

The sync functionality allows you to automatically propagate configurations from this repository to other repositories in your organization.

## Automatic Sync

The automatic sync is handled by the `.github/workflows/sync.yml` workflow.

### Trigger Conditions

The sync workflow runs automatically when:
- Changes are pushed to the `main` branch affecting:
  - `.github/**`
  - `.gitignore`
  - `.editorconfig`
  - `.prettierrc`
  - `docs/**`
  - `scripts/sync_all.sh`
- Manually triggered via workflow dispatch

### Configuration

Edit the workflow file to configure target repositories:

```yaml
# In .github/workflows/sync.yml
TARGET_REPOS="Citi-Rippler/repo1,Citi-Rippler/repo2,Citi-Rippler/repo3"
```

### Required Secrets

The sync workflow requires a GitHub token with the following permissions:
- `repo` - Full repository access
- `workflow` - Update GitHub Actions workflows

Add this token as a secret named `GH_TOKEN` in your repository settings.

## Manual Sync

Use the manual sync script for on-demand synchronization.

### Prerequisites

```bash
# Export your GitHub token
export GH_TOKEN='your_github_token_here'
```

### Usage

```bash
# Sync to default repositories
./scripts/sync_all.sh

# Sync to specific repositories
./scripts/sync_all.sh "owner/repo1,owner/repo2"

# Sync to a single repository
./scripts/sync_all.sh "owner/my-repo"
```

### What Gets Synced

The following items are synchronized:
- `.github/workflows/` - All workflow files
- `.github/dependabot.yml` - Dependency update configuration
- `.github/CODEOWNERS` - Code ownership rules
- `.github/ISSUE_TEMPLATE/` - Issue templates
- `.github/PULL_REQUEST_TEMPLATE.md` - PR template
- `.github/SECURITY.md` - Security policy
- `.gitignore` - Git ignore patterns
- `.editorconfig` - Editor configuration
- `.prettierrc` - Prettier configuration

### Sync Process

1. The script/workflow clones each target repository
2. Creates a new branch with timestamp
3. Copies the configured files
4. Commits the changes
5. Pushes to the target repository
6. (Optional) Creates a pull request

## Customization

### Adding Files to Sync

Edit the `SYNC_ITEMS` array in both:
- `.github/workflows/sync.yml`
- `scripts/sync_all.sh`

Example:
```bash
SYNC_ITEMS=(
  ".github/workflows/"
  ".github/dependabot.yml"
  # Add your custom files here
  "custom-config.yml"
  "my-scripts/"
)
```

### Excluding Repositories

To exclude certain repositories from automatic sync:
1. Use workflow dispatch with specific target list
2. Maintain an exclusion list in the workflow file

### Selective Sync

To sync only specific files to certain repositories, create separate sync workflows:

```yaml
# .github/workflows/sync-docs-only.yml
name: Sync Documentation Only
on:
  push:
    branches: [main]
    paths:
      - 'docs/**'

# Then customize the SYNC_ITEMS to only include docs/
```

## Troubleshooting

### Sync Failed

Common issues and solutions:

1. **Authentication failed**
   - Ensure `GH_TOKEN` is set correctly
   - Verify token has `repo` and `workflow` permissions

2. **Target repository not found**
   - Check repository name format: `owner/repo`
   - Verify repository exists and token has access

3. **Merge conflicts**
   - Review the created branch manually
   - Resolve conflicts in the target repository
   - Merge the sync PR manually

### Verifying Sync Status

Check the workflow runs:
```bash
gh run list --workflow=sync.yml
gh run view <run-id>
```

View logs:
```bash
gh run view <run-id> --log
```

## Best Practices

1. **Test First**: Test sync on a dummy repository before production
2. **Review Changes**: Always review sync PRs before merging
3. **Gradual Rollout**: Sync to a few repos first, then expand
4. **Monitor**: Check sync logs regularly for failures
5. **Document**: Keep track of which repos are synced
6. **Version Control**: Tag releases before major sync operations

## Examples

### Sync to Development Repos Only

```bash
./scripts/sync_all.sh "org/dev-repo1,org/dev-repo2"
```

### Sync After Major Changes

```bash
# After updating workflows
git tag -a v1.2.0 -m "Major workflow updates"
git push --tags
./scripts/sync_all.sh
```

### Dry Run (Manual Check)

```bash
# Clone target repo manually
git clone https://github.com/owner/target-repo
cd target-repo

# Copy files manually to review
cp -r /path/to/rippler/.github/workflows/ ./.github/

# Review changes
git diff

# If satisfied, push to a branch
git checkout -b sync-test
git add .
git commit -m "test: sync from rippler"
git push origin sync-test
```

## Security Considerations

1. **Token Security**: Never commit tokens to the repository
2. **Access Control**: Use tokens with minimal required permissions
3. **Audit Logs**: Monitor repository access logs
4. **Branch Protection**: Enable branch protection on target repos
5. **Review Process**: Require PR reviews for synced changes

## Support

For issues with sync functionality:
1. Check this documentation
2. Review workflow logs
3. Open an issue with the sync label
4. Contact repository maintainers
