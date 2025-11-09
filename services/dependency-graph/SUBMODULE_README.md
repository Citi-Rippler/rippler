# Converting to Submodule

This service is currently implemented directly in the main Rippler repository. To convert it to a submodule:

## Steps to Create Submodule

1. **Create a new repository** for the dependency-graph service:
   ```bash
   # On GitHub, create: rippler-dependency-graph-service
   ```

2. **Copy the service code** to the new repository:
   ```bash
   cd /tmp
   git clone https://github.com/Citi-Rippler/rippler-dependency-graph-service.git
   cd rippler-dependency-graph-service
   
   # Copy contents from main repo
   cp -r /path/to/rippler/services/dependency-graph/* .
   
   # Commit and push
   git add .
   git commit -m "Initial commit: dependency graph service"
   git push origin main
   ```

3. **Remove from main repo** and add as submodule:
   ```bash
   cd /path/to/rippler
   
   # Remove the directory
   git rm -rf services/dependency-graph
   git commit -m "Remove dependency-graph service directory"
   
   # Add as submodule
   git submodule add https://github.com/Citi-Rippler/rippler-dependency-graph-service.git services/dependency-graph
   git commit -m "Add dependency-graph as submodule"
   git push
   ```

4. **Update .gitmodules** entry (done automatically by git submodule add):
   ```
   [submodule "services/dependency-graph"]
       path = services/dependency-graph
       url = https://github.com/Citi-Rippler/rippler-dependency-graph-service.git
   ```

## Why Keep as Directory Initially?

For the initial implementation, keeping it as a directory in the main repo has advantages:
- Easier to develop and test integration
- Simpler PR review process
- No submodule complexity during development
- Can be converted to submodule later

## When to Convert?

Convert to a submodule when:
- The service is stable and tested
- Multiple teams need to work on it independently
- You want independent versioning
- The service needs its own CI/CD pipeline
