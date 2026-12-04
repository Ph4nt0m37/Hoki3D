# Hoki3D

# How to Run
After you run the program, go to <http://localhost:8080> to see the thin view.

Then, click "Upload Print" and upload an STL file. Next, specify your print settings and click "Add Print". You should then see the print job be added to the queue.
You can click on any of the prints in the queue to see the settings for that print. 

If you click "Get Admin" and put in the password "HOKIE", you will be redirected to the admin view. As as admin, if you click on any print, you can see the settings for the print along with the option to move the print in the queue or to cancel the print. If you click "Start Next Print" you can start the next print.

To run the tests, simply run all the tests in the tests/ directory.

# Attribution

| Class                   | Person       | Contribution                                  |
|-------------------------|--------------|-----------------------------------------------|
| DatabaseController.java | Paulo        | Implemented database access for print jobs    |
| DatabaseControllerTest.java | Phani    | Tested database operations                    |
| DemoApplicationTests.java | Paulo      | Tested application startup                    |
| Hoki3D.java             | Paulo        | Added the application entry point              |
| LinkMappings.java       | Paulo        | Added home-page routing and user cookies       |
| LinkMappingsTest.java   | Phani, Aniket | Tested page routing and cookie behavior        |
| PrintController.java    | Paulo        | Implemented print upload and queue APIs        |
| PrintControllerTest.java | Phani       | Tested print controller endpoints              |
| PrintJob.java           | Phani        | Implemented the print job model                |
| PrintJobTest.java       | Phani & Larry        | Tested print job fields and validation         |
| PrintQueue.java         | Paulo        | Implemented queue and print lifecycle actions  |
| PrintQueueTest.java     | Phani & Larry        | Tested queue and print operations              |
| PrintSettings.java      | Paulo        | Implemented print settings                     |
| PrintSettingsTest.java  | Phani        | Tested print settings behavior                 |
| PrintStatus.java        | Paulo        | Defined print lifecycle statuses               |
| SLQueue.java            | Phani        | Implemented a singly linked queue              |
| SLQueueTest.java        | Aniket        | Tested queue operations                        |
| User.java               | Paulo        | Implemented the user model                     |
| UserRole.java           | Paulo        | Defined user roles                             |
| UserTest.java           | Phani        | Tested user model behavior                     |
| Slideshow Presentation  | Phani, Larry, and Aniket | Created and wrote slides for presentation |

# Gen AI Note

We used AI as a tool during development to help fixing bugs, creating JUnit test cases, and understanding how certain parts of the project should work. For example, GenAI was used to solve issues with connecting SQLite, as it would often crash the program. It was also used to suggest fixes for strange HTML formatting which was difficult to fix.
