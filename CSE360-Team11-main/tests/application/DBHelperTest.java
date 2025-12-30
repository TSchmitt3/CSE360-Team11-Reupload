//package application;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.sql.SQLException;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.time.LocalDateTime;
//import java.util.*;
//
//import org.junit.jupiter.api.*;
//
//import databasePart1.*;
//import model.*;
//
///**
// * JUnit tests for verifying database operations related to questions, answers, and clarifications.
// */
//public class DBHelperTest {
//    private static DatabaseHelper dbHelper;
//    private static List<Question> testQuestions = new ArrayList<>();
//
//    @BeforeAll
//    public static void setup() throws SQLException {
//        dbHelper = new DatabaseHelper();
//        dbHelper.connectToDatabase();
//
//        // Use helper executeUpdate() to clear tables
//        dbHelper.executeUpdate("DELETE FROM clarifications");
//        dbHelper.executeUpdate("DELETE FROM answers");
//        dbHelper.executeUpdate("DELETE FROM questions");
//        System.out.println("Cleared all existing questions and answers from table before test.");
//
//        // create different test questions
//        testQuestions.clear();
//
//        Question q1 = new Question(-1, -1, "testUser1", "JUnit", "I'm new to JUnit. How do I use it?");
//        Question q2 = new Question(-1, -1, "testUser2", "Eclipse", "Where do I go in eclipse to see my github repo?");
//        Question q3 = new Question(-1, -1, "studentA", "SQL", "Is there somewhere I can get a quick tutorial on using the SQL stuff?");
//        Question q4 = new Question(-1, -1, "testUser2", "HW2", "Do we use JUnit for homework 2?");
//        Question q5 = new Question(-1, -1, "studentB", "Office Hours", "When are office hours?");
//        Question q6 = new Question(-1, -1, "testUser1", "cats", "Does anyone have funny pictures of their cats?");
//
//        q5.markResolved();
//
//        dbHelper.insertQuestion(q1);
//        dbHelper.insertQuestion(q2);
//        dbHelper.insertQuestion(q3);
//        dbHelper.insertQuestion(q4);
//        dbHelper.insertQuestion(q5);
//        dbHelper.insertQuestion(q6);
//
//        testQuestions.add(q1);
//        testQuestions.add(q2);
//        testQuestions.add(q3);
//        testQuestions.add(q4);
//        testQuestions.add(q5);
//        testQuestions.add(q6);
//
//        List<Question> questions = dbHelper.loadAllQs();
//        assertFalse(questions.isEmpty());
//        assertEquals(6, questions.size(), "Six questions inserted");
//
//        Runtime.getRuntime().addShutdownHook(new Thread(() -> dbHelper.closeConnection()));
//    }
//
//    @Test
//    public void testInsertAnswerOnPreLoadedQuestion() throws SQLException {
//        int questionId = dbHelper.loadAllQs().stream()
//                .filter(q -> q.getAuthor().equals("testUser1") && q.getTitle().equals("JUnit"))
//                .findFirst()
//                .map(Question::getQuestionId)
//                .orElseThrow(() -> new AssertionError("JUnit question not found"));
//
//        // Use dbHelper.prepareStatement(...) instead of dbHelper.getConnection()
//        try (PreparedStatement stmt = dbHelper.prepareStatement(
//                "SELECT question_id FROM questions WHERE title = ? AND author = ?")) {
//            stmt.setString(1, "JUnit");
//            stmt.setString(2, "testUser1");
//            try (ResultSet rs = stmt.executeQuery()) {
//                if (rs.next()) {
//                    questionId = rs.getInt("question_id");
//                }
//            }
//        }
//
//        assertTrue(questionId > 0, "Failed to retrieve JUnit question ID from database");
//
//        Answer answer = new Answer(1, 1, questionId, "studentA", "Use @Test annotation.",
//                LocalDateTime.now().toString().substring(0, 19), false);
//        dbHelper.insertAnswer(answer);
//
//        List<Answer> answers = dbHelper.loadAnswersForQs(questionId);
//
//        boolean found = answers.stream().anyMatch(a ->
//                a.getAuthor().equals("studentA") &&
//                        a.getContent().equals("Use @Test annotation.")
//        );
//
//        assertTrue(found, "Inserted answer not found in answers list.");
//    }
//
//    @Test
//    public void testInsertClarification() throws SQLException {
//        List<Question> results = dbHelper.searchQuestions("Eclipse", "testUser2", null);
//        assertFalse(results.isEmpty());
//        int questionId = results.get(0).getQuestionId();
//
//        // If you need to insert clarification in test, you can uncomment and use dbHelper.insertClarification(...)
//        // Clarification clarification = new Clarification(0, questionId, 0, recipientId, "studentA",
//        //      "Do you mean to import it or just to look at it?", LocalDateTime.now().toString().substring(0,19));
//        // dbHelper.insertClarification(clarification);
//
//        List<Clarification> clarifications = dbHelper.loadClarificationsforQ(questionId);
//
//        boolean found = clarifications.stream().anyMatch(c ->
//                c.getAuthor().equals("studentA") &&
//                        c.getContent().equals("Do you mean to import it or just to look at it?")
//        );
//
//        assertTrue(found, "Clarification not found in clarifications");
//    }
//
//    @Test
//    public void testSearchByKeyword() throws SQLException {
//        List<Question> results = dbHelper.searchQuestions("JUnit", null, null);
//        assertFalse(results.isEmpty(), "Expected search results, but got none.");
//        assertEquals(2, results.size(), "Expected 2 questions matching keyword 'JUnit'");
//    }
//
//    @Test
//    public void testSearchByAuthor() throws SQLException {
//        List<Question> results = dbHelper.searchQuestions(null, "testUser2", null);
//        assertFalse(results.isEmpty());
//        assertEquals(2, results.size(), "Expected 2 questions by 'testUser2'");
//    }
//
//    @Test
//    public void testSearchByStatus() throws SQLException {
//        List<Question> resolvedQs = dbHelper.searchQuestions(null, null, true);
//        List<Question> unresolved = dbHelper.searchQuestions(null, null, false);
//        assertFalse(resolvedQs.isEmpty(), "Q5 should be marked as resolved.");
//        assertEquals(1, resolvedQs.size(), "Expected one question set to resolved");
//        assertFalse(unresolved.isEmpty());
//        assertEquals(5, unresolved.size(), "Expected 5 unresolved questions");
//    }
//}
