# Paulo Korowajczuk Nader Writeup
1. What changed from the spec, and why?
We had to add a couple of classes such as the DatabaseController.java and PrintQueue.java because we realized that these classes would be required for adding a database and for separating the print queue from the controller. We also added a couple of methods across all of the classes as we realized we needed them.
2. What does “separation of concerns” mean to you after this project?
I now realize that separation of concerns is extremely impotrant for clean code and code readability. Separating each part of the code helps keep code maintainable and easy to read.
3. Where did keeping the model and view apart pay off?
When adding more complex features such as the print settings and the admin controls, keeping the model and view separate payed off as both of these features were relatively easy to add and each had it's own distinct section.
4. What did adding your D4 feature reveal about your design — and what would you draw differently if you started over?
Adding the print settings and the admin controls proved that the MVC structure was useful. These features were simple to add and took less time than features established before the MVC. If we started over, I might try to prioritize establishing the MVC early so that other features become simple to add.
5. Where did MVC feel like overhead, and how did you handle it?
There were some times when the MVC structure felt unnecessary, most notable in the print queue. Originally, the print queue was in the controller, but after getting feedback from the TA we realized we had to move it to the model in a seperate class. 
6. How did your approach to using GenAI shift across all three projects? (Draw on your GenAI notes from each deliverable.)
I learned that GenAI is really good when it comes to programming problems that have objective answers, such as test cases. Test cases don't have a lot of variation and are only really needed to confirm that code works, so how its implemented doesn't matter all that much. In earlier projects, I wrote test cases myself. But as the scope of the projects expanded, I realized that writing test cases myself would be extremely timeconsuming, so I delegated the task to GenAI.