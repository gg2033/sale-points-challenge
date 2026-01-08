Objective:
Update the project `.gitignore` file when new tools, configurations,
or generated files are introduced.

Rules:
- Do not remove existing ignore rules
- Do not ignore source code files
- Keep rules specific and avoid overly broad patterns
- Preserve the current style and structure of the file

Instructions:
1. Identify newly introduced tools (IDE, OS, framework, build tools)
2. Add only the ignore rules that are strictly necessary
3. Group rules by category using clear comments
4. Ensure existing rules remain untouched

Output format:
1. Brief explanation of the changes
2. Diff of the `.gitignore` file
3. Note if any rule is environment-specific
