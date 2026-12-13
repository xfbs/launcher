# Agents

Implementation of an Android launcher. Forked from Kvaesito. Goals:

- Search-first. Simlar to the upstream Kvaesito.
- Simple, but efficient. Don't overload it with features. Make sure everything
  works as intended, that it looks good.

## Writing style

These apply to written documentation (markdown files) and test in the
application.

- Terse writing style that is appropriate for technical writing.
- Try to avoid semicolons, em-dashes, and abbreviations (like + for and, or /
  for or).
- Keep information precise, accurate and appropriate for the reader.
- Use markup (bold, italic) sparingly.
- In markdown: headers always need a blank line underneath them, even h3.

## Commit style

> One-sentence summary of changes.
>
> Optionally: one or more paragraph giving more detail. Never use markdown
> syntax. Avoid bullet points. Give the reader enough inforation to get an
> idea of what this change does and why, but you don't need to give
> implementation details (unless neccessary).

- Don't add prefixes like "doc:" to commit messages.
- Don't reference internal or planning identifiers (eg M1) in commit messages.
  Focus only on the code: what it does, and why it changed.
- Make small, incremental commits, where each commit passes tests and checks.

## Coding style

- Every feature should have a matching unit test or UI test.
