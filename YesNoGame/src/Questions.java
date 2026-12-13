import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.URISyntaxException;
import java.security.CodeSource;


public class Questions implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	static String path = ""; 
	Question firstQuestion;
	
	Question currentQuestion;
	int noOfQuestions = 0;
	
	public Question getCurrentQuestion() {
		return currentQuestion;
	}
	
	public void startGame() {
		currentQuestion = firstQuestion;
	}
	
	public boolean isQuestionAnswer() {
		return !currentQuestion.isQuestion;
	}
	
	public boolean isEmpty() {
		return firstQuestion == null;
	}
	
	public String ask() {
		return currentQuestion.question;
	}
	
	public Question nextQuestion(boolean isYes) {
		if (isYes) {
			currentQuestion = currentQuestion.yes;
		}
		else {
			currentQuestion = currentQuestion.no;
		}
		return currentQuestion;
	}
		
	
	public void addNewQuestion(String question,String answer,Boolean isYes) {
		
		//Question previousQuestion = new Question();
		//previousQuestion = currentQuestion.parent;
		
		Question newQuestion = new Question();
		newQuestion.question = question;
		newQuestion.isQuestion = true;
		newQuestion.parent = currentQuestion.parent;
		newQuestion.parentYesResponse = currentQuestion.parentYesResponse;
		
		 Question newAnswer = new Question();
		 newAnswer.isQuestion = false;
		 newAnswer.question = answer;	
		 newAnswer.parent = newQuestion;
		
		if (isYes) {
			newQuestion.yes = newAnswer;
			newQuestion.no = currentQuestion;	
			newAnswer.parentYesResponse = true;
			currentQuestion.parentYesResponse = false;
			currentQuestion.parent = newQuestion;			
		}
		else {
			newQuestion.no = newAnswer;
			newQuestion.yes = currentQuestion;	
			newAnswer.parentYesResponse = false;
			currentQuestion.parentYesResponse = true;
			currentQuestion.parent = newQuestion;
		}
		
		if (newQuestion.parent == null) {
			firstQuestion = newQuestion;
		}
		else if (Boolean.TRUE.equals(newQuestion.parentYesResponse)) {
			newQuestion.parent.yes = newQuestion;
		}
		else {
			newQuestion.parent.no = newQuestion;
		}
		
	}
	

		public void displayTree(Question root){
			if(root!=null){
				displayTree(root.no);
				System.out.print(" " + root.question);
				displayTree(root.yes);
			}
		}
		
		public static void printBinaryTree(Question root, int level){
		    if(root==null)
		         return;
		    printBinaryTree(root.yes, level+1);
		    if(level!=0){
		        for(int i=0;i<level-1;i++)
		            System.out.print("|\t");
		            System.out.println("|-------"+root.question);
		    }
		    else
		        System.out.println(root.question);
		    printBinaryTree(root.no, level+1);
		}    
		
		public static String treeToString(Question root, int level) {
			StringBuilder sb = new StringBuilder();
			buildTreeString(root, level, sb);
			return sb.toString();
		}

		private static void buildTreeString(Question root, int level, StringBuilder sb) {
			if (root == null) {
				return;
			}
			buildTreeString(root.yes, level + 1, sb);
			if (level != 0) {
				for (int i = 0; i < level - 1; i++) {
					sb.append("|\t");
				}
				sb.append("|-------").append(root.question).append("\n");
			} else {
				sb.append(root.question).append("\n");
			}
			buildTreeString(root.no, level + 1, sb);
		}

		public int countQuestions() {
			return countQuestionsRecursive(firstQuestion);
		}

		private int countQuestionsRecursive(Question node) {
			if (node == null || !node.isQuestion) {
				return 0;
			}
			return 1 + countQuestionsRecursive(node.yes) + countQuestionsRecursive(node.no);
		}

		public static String getPath() {
			CodeSource codeSource = Questions.class.getProtectionDomain().getCodeSource();
			if (codeSource != null && codeSource.getLocation() != null) {
				try {
					File jarFile = new File(codeSource.getLocation().toURI().getPath());
					File parent = jarFile.getParentFile();
					if (parent != null) {
						return parent.getPath();
					}
				} catch (URISyntaxException e) {
					e.printStackTrace();
				}
			}
			return new File(".").getAbsolutePath();
		}

		private static String resolveFilePath(String filename) {
			File codeDirFile = new File(getPath(), filename);
			if (codeDirFile.exists()) {
				return codeDirFile.getPath();
			}
			File localFile = new File(filename);
			if (localFile.exists()) {
				return localFile.getPath();
			}
			File codeParent = new File(getPath());
			if (new File(codeParent, "Animal.ser").exists()) {
				return codeDirFile.getPath();
			}
			return localFile.getPath();
		}

		public static void saveGame(Questions game) throws IOException {
			path = resolveFilePath("game.ser");
			FileOutputStream fos = new FileOutputStream(path);
			ObjectOutputStream oos = new ObjectOutputStream(fos);
			oos.writeObject(game);
			oos.close();
		}

		public static Questions loadGame() throws IOException, ClassNotFoundException {
			path = resolveFilePath("game.ser");
			Questions newGame = new Questions();
			FileInputStream fis = new FileInputStream(path);
			ObjectInputStream ois = new ObjectInputStream(fis);
			newGame = (Questions) ois.readObject();
			ois.close();
			return newGame;
		}

		public static Questions loadAnimalGame() throws IOException, ClassNotFoundException {
			path = resolveFilePath("Animal.ser");
			Questions newGame = new Questions();
			FileInputStream fis = new FileInputStream(path);
			ObjectInputStream ois = new ObjectInputStream(fis);
			newGame = (Questions) ois.readObject();
			ois.close();
			return newGame;
		}





	
	public void addFirstQuestion(String question,String yesAnswer,String noAnswer) {
		Question newQuestion = new Question();
		newQuestion.question = question;
		newQuestion.isQuestion = true;
		
		 Question newYesAnswer = new Question();
		 newYesAnswer.isQuestion = false;
		 newYesAnswer.question = yesAnswer;	
		 newYesAnswer.parent = newQuestion;
		 newYesAnswer.parentYesResponse = true;
		 
		 Question newNoAnswer = new Question();
		 newNoAnswer.isQuestion = false;
		 newNoAnswer.question = noAnswer;	
		 newNoAnswer.parent = newQuestion;
		 newNoAnswer.parentYesResponse = false;
		
		 newQuestion.yes = newYesAnswer;
		
		 newQuestion.no = newNoAnswer;		
		
		currentQuestion = newQuestion;
		
		firstQuestion = newQuestion;
			
	}
	
public void askQuestion() {
		if (firstQuestion == null) { //new game
			
		}
		
	}
	
	

}
