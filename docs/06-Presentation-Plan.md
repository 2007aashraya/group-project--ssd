# Architect: 5-Minute Presentation Plan

The brief says the presentation is the **main** way you're assessed, and it must be a *technical* demonstration of **your own** contribution, not a product demo. Aim for 7 slides, about 40 seconds each.

| # | Slide | Show | Say (key points) | Criterion it wins |
|---|---|---|---|---|
| 1 | **My role** | Role 1 duties in a checklist, each ticked | "I designed the system everyone else built against, and managed quality." | Coverage |
| 2 | **Architecture** | Component diagram (spec §2) + server/client responsibility table | Why the work is balanced; the shared module prevents format mismatches | Significance, Integration |
| 3 | **Protocol & message formats** | Command table (typed `DataChannel` messages), error-code table, state diagram | Why commands are enums but styles are strings; errors via `sendErrorMessage`; Rule 1 (read all parameters first); per-client session object so threads don't share state | Significance, Integration |
| 4 | **Formatting design** | Word-splitting rules + example table; formatter class hierarchy (UML §4) | Interface + abstract classes; add a style by writing one class; one WordSplitter reused by 6 styles | Good practice |
| 5 | **UML: design → final** | Side-by-side or highlighted changes; exception class | UML matches the final code; what changed and why | Good practice, Integration |
| 6 | **Quality: reviews + UAT** | Screenshot of a GitHub PR review comment + fix commit; review metrics table; UAT pass rate | "X issues found across 6 reviews, all resolved; 25/25 UAT passed" | Good practice, Integration |
| 7 | **Management** | Gantt, branch graph (`git log --graph` or GitHub Insights), project board screenshot | Milestones hit, how risks were handled, branches I contributed to | Significance |

### Tips
- Use **real evidence** (screenshots of GitHub, real diagrams, real UAT sheet). The marker is looking for proof you did it.
- Point out where **other members' work plugs into yours** (e.g. "the test engineer's 40 tests are written directly against my status-code table"). That's the integration criterion.
- Rehearse with a timer. 5 minutes goes very fast.
- Be ready for questions like *"Why typed messages instead of one line of text?"*, *"What happens if two clients connect?"*, *"How would you add a new style?"*, *"Why checked exceptions?"*. The answers are all in the spec, §3–§9.
