package ornella.aitchath.morpion.vue;

import javafx.beans.binding.Bindings;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import ornella.aitchath.morpion.model.Owner;
import ornella.aitchath.morpion.model.TicTacToeModel;

public class TicTacToeSquare extends Label {

    private static final TicTacToeModel model = TicTacToeModel.getInstance();

    public TicTacToeSquare(final int row, final int column) {

        setMinSize(100, 100);
        setFont(new Font(40));
        setStyle("-fx-border-color: black; -fx-alignment: center;");

        // -------------------------
        // TEXTE : X / O / vide
        // -------------------------
        textProperty().bind(
                Bindings.createStringBinding(() -> {
                    Owner o = model.getSquare(row, column).get();
                    return switch (o) {
                        case FIRST -> "X";
                        case SECOND -> "O";
                        default -> "";
                    };
                }, model.getSquare(row, column))
        );

        // -------------------------
        // POLICE PLUS GRANDE SI CASE GAGNANTE
        // -------------------------
        fontProperty().bind(
                Bindings.when(model.getWinningSquare(row, column))
                        .then(new Font(60))
                        .otherwise(new Font(40))
        );

        // -------------------------
        // CLICK POUR JOUER
        // -------------------------
        setOnMouseClicked(e -> model.play(row, column));

        // -------------------------
        // HOVER (VERT si jouable, ROUGE sinon)
        // -------------------------
        setOnMouseEntered(e -> {

            boolean canPlay = model.legalMove(row, column).get();

            if (canPlay) {
                setStyle("-fx-border-color: black; -fx-alignment: center; -fx-background-color: lightgreen;");
            } else {
                setStyle("-fx-border-color: black; -fx-alignment: center; -fx-background-color: lightcoral;");
            }
        });

        setOnMouseExited(e ->
                setStyle("-fx-border-color: black; -fx-alignment: center;")
        );
    }
}
