# Project workflow

Use English for all code, documentation, issues, and pull requests.

1. Create an issue before starting a change.
2. Create a branch from `main` named `<issue-number>-<description>`, for
   example `12-add-scramble-api`. For a hotfix or small change, the issue number
   alone is acceptable, for example `12`.
3. Prefer OpenSpec to plan and track changes. Adjust the level of detail to
   the size of the change.
4. Implement and verify the change, then create a pull request linked to the
   issue. Include the tests performed and any concerns.
5. Never merge automatically: the user performs all merges into `main` manually.

## Commits

Follow [Conventional Commits](https://www.conventionalcommits.org/):
`<type>(<optional scope>): <description>`, for example
`feat(backend): add scramble endpoint`.

## Security

- Consider the security implications of changes, particularly network
  exposure, permissions, dependencies, and secrets.
- Do not commit secrets, private `.env` files, or keys.
- Explicitly report risks and any checks not performed in the pull request.
