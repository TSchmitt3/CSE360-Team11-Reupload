//package application;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import org.junit.jupiter.api.*;
//
//import databasePart1.DatabaseHelper;
//import logic.StatusData;
//import model.Answers;
//import model.Question;
//import model.Answer;
//import model.Questions;
//import model.User;
//import logic.Result;
//
//import java.sql.SQLException;
//import java.util.List;
//
//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
//public class StatusTests {
//
// 	private static DatabaseHelper dbHelper;
// 	
// 	private static Answers answersManager;
//    private static Questions questionsManager;
//
//    private int questionId;
//    private int answer1Id;
//    private int answer2Id;
//    private User privilegedUser;
// 	
//    @BeforeAll
//    public static void setUp() throws SQLException {
//    	dbHelper = new DatabaseHelper();
//        dbHelper.connectToDatabase();
//        
////        // Use helper executeUpdate() to clear tables
////        dbHelper.executeUpdate("DELETE FROM clarifications");
////        dbHelper.executeUpdate("DELETE FROM answers");
////        dbHelper.executeUpdate("DELETE FROM questions");
////        System.out.println("Cleared all existing questions and answers from table before test.");
////        
////        answersManager = new Answers(dbHelper);
////        questionsManager = new Questions(dbHelper);
//        
//        StatusData.databaseHelper = dbHelper;
////        StatusData.answers = answersManager;
////        StatusData.questions = questionsManager;
//        
//        Runtime.getRuntime().addShutdownHook(new Thread(() -> dbHelper.closeConnection()));
//    }
//    
//    @BeforeEach
//    public void initEach() throws SQLException {
//
//    	dbHelper.executeUpdate("DELETE FROM clarifications");
//        dbHelper.executeUpdate("DELETE FROM answers");
//        dbHelper.executeUpdate("DELETE FROM questions");
//        
//        answersManager = new Answers(dbHelper);
//        questionsManager = new Questions(dbHelper);
//        
//        StatusData.answers = answersManager;
//        StatusData.questions = questionsManager;
//        
//        // Create a fresh question
//        Result rQ = questionsManager.create(
//                1234,
//                "testAuthor",
//                "JUnit Question",
//                "Body",
//                List.of()
//        );
//        assertTrue(rQ.isSuccess(), "Failed to create question in @BeforeEach");
//        Question q = (Question) rQ.getData();
//        questionId = q.getQuestionId();
//        System.out.println("Question id = " + questionId + ", status = " + q.isResolved());
//        assertFalse(q.isResolved());
//        
//        Answer ans1 = (Answer) answersManager
//                .create(200, questionId, "u1", "Answer 1")
//                .getData();
//        Answer ans2 = (Answer) answersManager
//                .create(201, questionId, "u2", "Answer 2")
//                .getData();
//        answer1Id = ans1.getAnswerId();
//        answer2Id = ans2.getAnswerId();
//        
//        privilegedUser = new User(
//                999,
//                "privUser",
//                "privUser",
//                User.Role.INSTRUCTOR,
//                "",
//                "",
//                ""
//        );
//        StatusData.currUser = privilegedUser;
//        
//        System.out.println("Answers currently in DB: " + dbHelper.loadAllAnswers().size());
//        for (Answer a : dbHelper.loadAllAnswers()) {
//            System.out.println("A#" + a.getAnswerId() + " for Q" + a.getQuestionId() + 
//                " isSolution=" + a.isSolution());
//        }
//    }
//    
//    @Test
//    @Order(1)
//    public void testMarkSolutionSetsAnswerAndQuestionResolved() throws SQLException {
//    	
//        // Initially question status = "Unresolved"
//        Question qBefore = dbHelper.getQuestionById(questionId);
//        assertFalse(qBefore.isResolved());
//
//        // Mark answer1 as solution
//        Result a1 = StatusData.answers.setSolution(answer1Id, true);
//        assertTrue(a1.isSuccess(), "Expected setSolution to succeed");
//
//        // Check answer1 status
//        Answer a1After = dbHelper.getAnswerById(answer1Id);
//        assertTrue(a1After.isSolution(), "Answer1 should be marked solution");
//
//        // Check question status now resolved
//        Question qAfter = dbHelper.getQuestionById(questionId);
//        assertTrue(qAfter.isResolved(), "Question should become resolved when a solution is marked");
//    }
//
//    @Test
//    @Order(2)
//    public void testUnmarkSolutionKeepsCorrectlyUpdatesQuestion() throws SQLException {
//        
//        answersManager.setSolution(answer1Id, true);
//        answersManager.setSolution(answer2Id, true);
//
//        // unmark answer1
//        answersManager.setSolution(answer1Id, false);
//        //answer1Id = dbHelper.getAnswerById(answer1Id);
//        assertFalse(dbHelper.getAnswerById(answer1Id).isSolution(), "Answer1 should be unmarked");
//
//        // answer2 still solution
//        assertTrue(dbHelper.getAnswerById(answer2Id).isSolution(), "Answer 2 is still a solution");
//
//        // question should stay Resolved because another answer (a2) is still solution
//        Question q = dbHelper.getQuestionById(questionId);
//        assertTrue(q.isResolved(), "Question should remain resolved if any answer is still solution");
//    }
//
//    @Test
//    @Order(3)
//    public void testUnmarkSolutionAndNoOtherSolutionsMakesQuestionUnresolved() throws SQLException {
//        
//        answersManager.setSolution(answer1Id, true);
//        answersManager.setSolution(answer2Id, true);
//        // unmark answer1
//        answersManager.setSolution(answer1Id, false);
//        answersManager.setSolution(answer2Id, false);
//        assertFalse(dbHelper.getAnswerById(answer1Id).isSolution(), "Answer1 should be unmarked");
//        assertFalse(dbHelper.getAnswerById(answer2Id).isSolution(), "Answer2 should be unmarked");
//
//        // Check question now becomes Unresolved because no answers marked
//        Question q = dbHelper.getQuestionById(questionId);
//        System.out.println("From test case, status = " + q.isResolved());
//        assertFalse(q.isResolved(), "Question should revert to Unresolved when no answer is marked");
//    }
//
//    @Test
//    @Order(4)
//    public void testNonPrivilegedUserCannotMarkSolution() throws SQLException {
//        // Set current user to a non‑privileged
//        StatusData.currUser = new User(5678, "normalUser", "unpriv", User.Role.STUDENT, "", "", "");
//
//        // Attempt mark as solution
//        Result result = answersManager.setSolution(answer1Id, true);
//        assertFalse(result.isSuccess(), "Non privileged user should not be able to mark a solution");
//
//        // Status unchanged
//        assertFalse(dbHelper.getAnswerById(answer1Id).isSolution());
//        Question q = dbHelper.getQuestionById(questionId);
//        assertFalse(q.isResolved());
//    }
//}
//
