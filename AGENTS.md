# Agent Rules for aoc2026

## Protected folders

The folders named `day01`, `day02`, `day03`, and so on (any folder matching `day` followed by digits) contain the owner's personal Advent of Code solutions. AI agents must never read, create, edit, overwrite, rename, move, or delete any file inside these folders, including `input.txt`, `example.txt`, and the Ruby files.

When the owner wants help with a solution, the agent should ask the owner to paste the relevant code into the chat and should describe any suggestions in chat for the owner to apply.

## Enforcement

The `aoc-integrity` hook, defined in `.claude/hooks/aoc-integrity.rb`, runs `PreToolUse` to ensure Claude cannot see or modify any problem content.

## Everything else

Files outside the `dayNN` folders, such as `Runner.java` and the `util` package, can be read and changed when the owner asks for it.
