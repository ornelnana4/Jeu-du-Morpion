package ornella.aitchath.morpion.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import ornella.aitchath.morpion.model.Owner;
import ornella.aitchath.morpion.model.TicTacToeModel;
import ornella.aitchath.morpion.vue.TicTacToeSquare;

public class TicTacToeController {

    @FXML
    private GridPane grid;

    @FXML
    private Button restartButton;

    @FXML
    private Label scoreX;

    @FXML
    private Label scoreO;

    @FXML
    private Label freeCells;

    @FXML
    private Label endMessage;

    private TicTacToeModel model = TicTacToeModel.getInstance();

    @FXML
    public void initialize() {

        // Remplir la grille 3x3
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                TicTacToeSquare square = new TicTacToeSquare(i, j);
                grid.add(square, j, i);
            }
        }
  // Bouton Restart
        restartButton.setOnAction(e -> model.restart());

        // Bindings des scores
        scoreX.textProperty().bind(
                model.getScore(Owner.FIRST).asString("X : %d")
        );

        scoreO.textProperty().bind(
                model.getScore(Owner.SECOND).asString("O : %d")
        );

        // Cases libres
        freeCells.textProperty().bind(
                model.getScore(Owner.NONE).asString("Cases libres : %d")
        );

        // Message de fin
        endMessage.textProperty().bind(
                model.getEndOfGameMessage()
        );
        // 🔥 COULEURS DYNAMIQUES DES SCORES (AJOUT ICI)
        // ---------------------------------------------------------
        scoreX.styleProperty().bind(
                Bindings.when(model.turnProperty().isEqualTo(Owner.FIRST))
                        .then("-fx-background-color: cyan; -fx-padding: 5; -fx-font-weight: bold;")
                        .otherwise("-fx-background-color: lightcoral; -fx-padding: 5;")
        );

        scoreO.styleProperty().bind(
                Bindings.when(model.turnProperty().isEqualTo(Owner.SECOND))
                        .then("-fx-background-color: cyan; -fx-padding: 5; -fx-font-weight: bold;")
                        .otherwise("-fx-background-color: lightcoral; -fx-padding: 5;")
        );
        
    }
}
