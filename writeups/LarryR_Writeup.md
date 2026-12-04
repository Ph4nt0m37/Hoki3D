# Larry Racey-Rubalcado Writeup

1. What changed from the spec, and why?
	An additional three classes were added: DatabaseController, PrintQueue, and PrintSettings. These classes, particularly databasecontroller and printqueue, were needed to resolve issues between the model and the controller. As a result of these changes the original classes we had needed to be updated, which was done through the addition of methods and adjusting parameters. 


2. What does “separation of concerns” mean to you after this project?
	Focusing on separation of concerns before starting code will ease the merging process. In other words, when you are to have two separate pieces, such as controller and model, it is easiest to spend most time defining what each piece needs specifically, so that you are not stuck resolving discrepancies mid coding process. 


3. Where did keeping the model and view apart pay off?
	Keeping the model and view apart made it easier to add changes to them. 


4. What did adding your D4 feature reveal about your design — and what would you draw differently if you started over?
	We were able to add some stretch goals in the D4 deliverable: printSettings and admin controls. These addtions weren't cumbersome to add, but their additions did provoke changes to some test classes other than their own. The test classes revealed some flaws in our design but we were able to fix them. 


5. Where did MVC feel like overhead, and how did you handle it?
	MVC structure felt limiting at first. However, after discussions with the TA and the ease of addition of certain aspects to view and model, the structure became ideal and understandable.


6. How did your approach to using GenAI shift across all three projects? (Draw on your GenAI notes from each deliverable.)
	My approach to GenAI hadn't changed. I used it for test classes and took some suggestions when revising code but not all. Some revisions were unnecessary or extended beyond the scope of the projects intended functionality. 
