Aniket Nair-Das Writeup

1. What changed from the spec, and why?
We added DatabaseController, PrintQueue, PrintSettings, PrintStatus, and admin controls. The database lets print jobs and queue data survive restarts. After TA feedback, we moved the queue out of the controller into its own class. Existing classes also gained methods and adjusted parameters to match.

2. What does "separation of concerns" mean to you after this project?
It means giving the model, view, and controller each a clear job, which keeps the code readable and maintainable. It also taught us to define what each piece needs before coding, so we aren't resolving mismatches mid-project.

3. Where did keeping the model and view apart pay off?
Complex features like print settings and admin controls were easy to add because each had its own section. It also made testing easier. We could mock the queue and database to test the controller, and test PrintJob and SLQueue directly.

4. What did adding your D4 feature reveal about your design, and what would you draw differently?
The print settings and admin controls were quick to add, which showed the MVC structure paid off. Their tests also exposed flaws, like missing constructors and unclear defaults, which we fixed. If we started over, we'd set up MVC early and plan public methods and test cases before implementing.

5. Where did MVC feel like overhead, and how did you handle it?
It felt limiting at first, especially with the print queue, which we moved out of the controller after TA feedback. It also felt excessive for tiny behaviors, so we tested model classes directly and mocked dependencies only for controller tests.

6. How did your approach to using GenAI shift across all three projects?
We leaned on GenAI more for test cases, since they have objective answers and writing them by hand became too time-consuming as the projects grew. We reviewed its output and took only some suggestions, since some went beyond project scope. It helped with repetitive work but didn't replace our understanding of the code.



