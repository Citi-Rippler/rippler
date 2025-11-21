---
sidebar_position: 5
---

# Contribution Guide

Thank you for your interest in contributing to this project! This guide will help you get started.

## 🤝 Code of Conduct

By participating in this project, you agree to abide by our Code of Conduct. Please read it before contributing.

## 🐛 Reporting Bugs

If you find a bug, please create an issue using our [Bug Report template](../.github/ISSUE_TEMPLATE/bug_report.md).

Include:
- Clear description of the issue
- Steps to reproduce
- Expected vs actual behavior
- Environment details (OS, version, etc.)
- Screenshots if applicable

## 💡 Suggesting Features

We welcome feature suggestions! Please use our [Feature Request template](../.github/ISSUE_TEMPLATE/feature_request.md).

Include:
- Clear description of the feature
- Use case and benefits
- Possible implementation approach
- Examples or mockups if applicable

## 🔧 Development Setup

1. **Fork the repository**
   ```bash
   # Click the "Fork" button on GitHub
   ```

2. **Clone your fork**
   ```bash
   git clone https://github.com/YOUR_USERNAME/rippler.git
   cd rippler --recurse-submodules
   ```

3. **Add upstream remote**
   ```bash
   git remote add upstream https://github.com/Citi-Rippler/rippler.git
   ```

4. **Create a branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

## 📝 Making Changes

### Code Style

We use automated tools to enforce code style:
- **JavaScript/TypeScript**: ESLint + Prettier
- **Python**: Flake8 + Black
- **Java**: Checkstyle

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

Types:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

Examples:
```
feat(auth): add OAuth2 login support

fix(api): resolve null pointer exception in user service

docs(readme): update installation instructions
```

### Testing

Ensure all tests pass before submitting:

```bash
# Node.js
npm test

# Python
pytest

# Java Maven
mvn test

# Java Gradle
./gradlew test
```

### Linting

Run linters before committing:

```bash
# Node.js
npm run lint

# Python
flake8 .

# Java Maven
mvn checkstyle:check

# Java Gradle
./gradlew checkstyleMain
```

## 📤 Submitting Changes

1. **Commit your changes**
   ```bash
   git add .
   git commit -m "feat: add new feature"
   ```

2. **Keep your branch updated**
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

3. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

4. **Create a Pull Request**
   - Go to the original repository
   - Click "New Pull Request"
   - Select your fork and branch
   - Fill out the PR template
   - Submit the PR

## ✅ Pull Request Checklist

Before submitting a PR, ensure:
- [ ] Code follows the project's style guidelines
- [ ] All tests pass
- [ ] New tests are added for new features
- [ ] Documentation is updated
- [ ] Commit messages follow conventions
- [ ] Branch is up-to-date with main
- [ ] PR description clearly explains changes

## 🔍 Code Review Process

1. **Automated Checks**: CI/CD pipelines run automatically
2. **Maintainer Review**: A maintainer will review your PR
3. **Feedback**: Address any requested changes
4. **Approval**: Once approved, your PR will be merged

### Review Timeline
- Initial response: Within 2-3 business days
- Full review: Within 1 week
- Complex features may take longer

## 📚 Additional Guidelines

### Branch Naming
- `feature/feature-name` - New features
- `fix/bug-description` - Bug fixes
- `docs/description` - Documentation
- `refactor/description` - Code refactoring

### PR Size
- Keep PRs focused and small
- Large changes should be split into multiple PRs
- Discuss major changes in an issue first

### Documentation
- Update README if adding features
- Add inline comments for complex logic
- Update API documentation if applicable

## 🆘 Getting Help

If you need help:
- Check the [Getting Started guide](./getting-started.md)
- Ask in GitHub Discussions
- Comment on the related issue
- Contact maintainers

## 🎉 Recognition

Contributors are recognized in:
- [Contributors page](https://github.com/hanisntsolo/rippler/graphs/contributors)
- Release notes
- Project documentation

Thank you for contributing! 🙌
