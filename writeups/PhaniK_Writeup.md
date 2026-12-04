# Phani Kalluri Writeup

1. What changed from the spec, and why?

We added saved print data, print settings and statuses, and admin controls. The database was needed so print jobs and queue data would survive restarts. Print settings let users choose how their prints should be made, statuses show where a print is in the process, and admin controls let authorized users manage queued prints. DatabaseController handles saved print information, while PrintQueue keeps queue operations separate from the HTTP controller. PrintStatus and PrintSettings describe the state and options for a print.

2. What does “separation of concerns” mean to you after this project?

To me, separation of concerns means giving the model, view, and controller clear jobs. The model stores print and queue data. The view shows that data and sends user actions. The controller handles requests and sends back responses. I noticed this while writing tests. PrintJob tests focused on data and validation, SLQueue tests focused on queue behavior, and controller tests used fake dependencies. The classes still work together, but they do not need to know too much about each other.

3. Where did keeping the model and view apart pay off?

Keeping the model and view apart helped me test the controller. I could mock the queue and database instead of starting the browser or using the real database. I could also test PrintJob and SLQueue directly. This made it easier to see when a failure came from a model method or from the controller.

4. What did adding your D4 feature reveal about your design — and what would you draw differently if you started over?

The D4 feature showed me that tests can expose weak parts of a design. When I wrote tests for PrintJob and SLQueue, missing constructors and unclear default values became obvious. If I started over, I would plan the public methods and test cases before the implementation. I would also keep test setup consistent so the tests are easier to read.

5. Where did MVC feel like overhead, and how did you handle it?

MVC felt unnecessary at times for very small behaviors. Testing a PrintJob getter did not need the Spring controller or database. I handled this by testing model and queue classes directly. I only mocked their dependencies when testing controller responses, instead of starting the whole application.

6. How did your approach to using GenAI shift across all three projects? (Draw on your GenAI notes from each deliverable.)

My use of GenAI changed during these projects. At first, I used it to help understand unfamiliar code. Later, I gave it smaller tasks, such as helping write JUnit tests or finding mismatches between a test and the real class. I still checked its work and ran or reviewed the tests myself. GenAI helped with repetitive work, but it did not replace my understanding of the code.