package gui;


import javafx.application.Application;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.YatzyDice;

public class YatzyGui extends Application {
	

	@Override
	public void start(Stage stage) {
		stage.setTitle("Yatzy");
		GridPane pane = new GridPane();
		this.initContent(pane);

		Scene scene = new Scene(pane);
		stage.setScene(scene);
		stage.setResizable(false);
		stage.show();
	}

	// -------------------------------------------------------------------------

	// Shows the face values of the 5 dice.
	private TextField[] txfValues;
	// Shows the hold status of the 5 dice.
	private CheckBox[]  chbHolds;
	// Shows the results previously selected .
	// For free results (results not set yet), the results
	// corresponding to the actual face values of the 5 dice are shown.
	private TextField[] txfResults;
	// Shows points in sums, bonus and total.
	private TextField txfSumSame, txfBonus, txfSumOther, txfTotal;
	// Shows the number of times the dice has been rolled.
	private Label lblRolled;

	private Button btnRoll;

	private void initContent(GridPane pane) {
		pane.setGridLinesVisible(false);
		pane.setPadding(new Insets(10));
		pane.setHgap(10);
		pane.setVgap(10);

		// ---------------------------------------------------------------------

		GridPane dicePane = new GridPane();
		pane.add(dicePane, 0, 0);
		dicePane.setGridLinesVisible(false);
		dicePane.setPadding(new Insets(10));
		dicePane.setHgap(10);
		dicePane.setVgap(10);
		dicePane.setStyle("-fx-border-color: black");

		// initialize txfValues, chbHolds, btnRoll and lblRolled
		txfValues = new TextField[5];
		chbHolds = new CheckBox[5];

		for (int i = 0; i < 5; i++) {
			txfValues[i] = new TextField();
			txfValues[i].setPrefHeight(60);
			txfValues[i].setPrefWidth(60);
			txfValues[i].setAlignment(Pos.CENTER);

			chbHolds[i] = new CheckBox("Hold");

			dicePane.add(txfValues[i], i, 0);
			dicePane.add(chbHolds[i], i, 1);
		}

		lblRolled = new Label("Rolled: 0");
		btnRoll = new Button("roll");

		dicePane.add(lblRolled, 4, 2);
		dicePane.add(btnRoll, 3, 2);
		btnRoll.setOnAction(actionEvent -> this.btnRollAction());
		// ---------------------------------------------------------------------

		GridPane scorePane = new GridPane();
		pane.add(scorePane, 0, 1);
		scorePane.setGridLinesVisible(false);
		scorePane.setPadding(new Insets(10));
		scorePane.setVgap(5);
		scorePane.setHgap(10);
		scorePane.setStyle("-fx-border-color: black");

		// Nem måde at skrive Labels in på
		String[] labels = {"1-s", "2-s", "3-s", "4-s", "5-s", "6-s",
				"One pair", "Two pairs", "Three Same", "Four Same",
				"Full House", "Small Straight", "Large Straight",
				"Chance", "Yatzy"};

		txfResults = new TextField[15];
		for (int i = 0; i < txfResults.length; i++) {
			txfResults[i] = new TextField();
			txfResults[i].setOnMouseClicked(event -> this.chooseFieldAction(event));
			scorePane.add(new Label(labels[i]), 0, i);
			scorePane.add(txfResults[i], 1, i);
		}

		txfSumSame = new TextField("0");
		txfBonus = new TextField("0");
		txfSumOther = new TextField("0");
		txfTotal = new TextField("0");

		scorePane.add(new Label("sum:"), 2,5);
		scorePane.add(txfSumSame, 3, 5);

		scorePane.add(new Label("Bonus:"), 4, 5);
		scorePane.add(txfBonus,5,5);

		scorePane.add(new Label("Sum:"), 2, 14);
		scorePane.add(txfSumOther, 3, 14);

		scorePane.add(new Label("Total:"), 4, 14);
		scorePane.add(txfTotal, 5, 14);
	}
	// -------------------------------------------------------------------------
	private int rollCount = 0;
	private YatzyDice yatzy = new YatzyDice();

	// Create a method for btnRoll's action.
	// Hint: Create small helper methods to be used in the action method.
	private void btnRollAction() {
		boolean[] holds = new boolean[5];
		for (int i = 0; i < 5; i++) {
			holds[i] = chbHolds[i].isSelected();
		}

		yatzy.throwDice(holds);

		for (int i = 0; i < 5; i++) {
			txfValues[i].setText("" + yatzy.getValues()[i]);
		}

		rollCount++;
		lblRolled.setText("Rolled: " + rollCount);
	}
	// -------------------------------------------------------------------------

	// Create a method for mouse click on one of the text fields in txfResults.
	// Hint: Create small helper methods to be used in the mouse click method.

	private void chooseFieldAction(Event event) {
		TextField txt = (TextField) event.getSource();

			// Find index
			int index = -1;
			for (int i = 0; i < txfResults.length; i++) {
				if (txfResults[i] == txt) {
					index = i;
				}
			}

			// Hvis feltet allerede er valgt, stop
			if (!txt.getText().isEmpty()) {
				return;
			}

			// Hent rigtige resultater
			int[] results = yatzy.getResults();

			// Sæt valgt resultat sort
			txt.setText("" + results[index]);
			txt.setStyle("-fx-text-fill: black;");

			// Opdatere summen
			updateScores();

			// Nulstil kast
			rollCount = 0;
			lblRolled.setText("Rolled: 0");
			yatzy.resetThrowCount();

			// Nulstil terninger
			for (int i = 0; i < 5; i++) {
				txfValues[i].setText("");
				chbHolds[i].setSelected(false);
		}
	}

	private void updateScores() {
		int sumSame = 0;

		// lægger tallene samme fra 1's - 6's
		for (int i = 0; i < 6; i++) {
			String text = txfResults[i].getText();
			if (!text.isEmpty()) {
				sumSame += Integer.parseInt(text);
			}
		}

		// Giver bonus hvis man får 63 eller mere point i 1's - 6's
		int bonus = 0;
		if (sumSame >= 63) {
			bonus = 50;
		}

		// lægger tallene samme fra one pair - Yatzy sammen
		int sumOther = 0;
		for (int i = 6; i < txfResults.length; i++) {
			String text = txfResults[i].getText();
			if (!text.isEmpty()) {
				sumOther += Integer.parseInt(text);
			}
		}

		// lægger den totale sum sammen fra alle 3 felter
		int total = sumSame + bonus + sumOther;

		// lægger summerne ind i de korrespondancerne pladser
		txfSumSame.setText("" + sumSame);
		txfBonus.setText("" + bonus);
		txfSumOther.setText("" + sumOther);
		txfTotal.setText("" + total);
	}
}