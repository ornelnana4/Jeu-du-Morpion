package ornella.aitchath.morpion.model;


import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.StringExpression;
import javafx.beans.binding.NumberExpression;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.*;

public class TicTacToeModel {

    private final static int BOARD_WIDTH = 3;
    private final static int BOARD_HEIGHT = 3;
    private final static int WINNING_COUNT = 3;

    private final ObjectProperty<Owner> turn = new SimpleObjectProperty<>(Owner.FIRST);

    private final ObjectProperty<Owner> winner = new SimpleObjectProperty<>(Owner.NONE);

    private final ObjectProperty<Owner>[][] board;
    private final BooleanProperty[][] winningBoard;

    private TicTacToeModel() {

        board = new ObjectProperty[BOARD_HEIGHT][BOARD_WIDTH];
        winningBoard = new BooleanProperty[BOARD_HEIGHT][BOARD_WIDTH];

        for(int i = 0; i < BOARD_HEIGHT; i++){
            for(int j = 0; j < BOARD_WIDTH; j++){
                board[i][j] = new SimpleObjectProperty<>(Owner.NONE);
                winningBoard[i][j] = new SimpleBooleanProperty(false);
            }
        }
    }

    public static TicTacToeModel getInstance() {
        return TicTacToeModelHolder.INSTANCE;
    }

    private static class TicTacToeModelHolder {
        private static final TicTacToeModel INSTANCE = new TicTacToeModel();
    }

    // -------------------------
    // PROPRIÉTÉS
    // -------------------------

    public final ObjectProperty<Owner> turnProperty() {
        return turn;
    }

    public final ObjectProperty<Owner> getSquare(int row, int column) {
        return board[row][column];
    }

    public final BooleanProperty getWinningSquare(int row, int column) {
        return winningBoard[row][column];
    }

    public void setWinner(Owner w) {
        winner.set(w);
    }

    // -------------------------
    // RESTART
    // -------------------------

    public void restart() {

        winner.set(Owner.NONE);
        turn.set(Owner.FIRST);

        for(int i = 0; i < BOARD_HEIGHT; i++){
            for(int j = 0; j < BOARD_WIDTH; j++){
                board[i][j].set(Owner.NONE);
                winningBoard[i][j].set(false);
            }
        }
    }

    // -------------------------
    // JEU
    // -------------------------

    public boolean validSquare(int row, int column) {
        return board[row][column].get() == Owner.NONE
                && winner.get() == Owner.NONE;
    }

    private void nextPlayer() {
        turn.set(turn.get().opposite());
    }

    public void play(int row, int column) {

        if(!validSquare(row, column)){
            return;
        }

        board[row][column].set(turn.get());

        checkWinner();

        if(winner.get() == Owner.NONE && noMoreMoves()){
            winner.set(Owner.NONE); // match nul
        }

        if(winner.get() == Owner.NONE){
            nextPlayer();
        }
    }

    // -------------------------
    // SCORE
    // -------------------------

    public NumberExpression getScore(Owner owner) {

        IntegerProperty score = new SimpleIntegerProperty(0);

        for(int i = 0; i < BOARD_HEIGHT; i++){
            for(int j = 0; j < BOARD_WIDTH; j++){

                int r = i;
                int c = j;

                board[r][c].addListener((obs, oldVal, newVal) -> {

                    int count = 0;

                    for(int x = 0; x < BOARD_HEIGHT; x++){
                        for(int y = 0; y < BOARD_WIDTH; y++){
                            if(board[x][y].get() == owner){
                                count++;
                            }
                        }
                    }

                    score.set(count);

                });

            }
        }

        return score;
    }

    // -------------------------
    // FIN DU JEU
    // -------------------------

    public BooleanBinding gameOver() {
        return winner.isNotEqualTo(Owner.NONE)
                .or(new BooleanBinding() {
                    @Override
                    protected boolean computeValue() {
                        return noMoreMoves();
                    }
                });
    }

    private boolean noMoreMoves() {
        for(int i = 0; i < BOARD_HEIGHT; i++){
            for(int j = 0; j < BOARD_WIDTH; j++){
                if(board[i][j].get() == Owner.NONE){
                    return false;
                }
            }
        }
        return true;
    }

    public StringExpression getEndOfGameMessage() {
    	    return new StringBinding() {

    	        {
    	            // On lie le binding à winner ET à toutes les cases
    	            super.bind(winner);

    	            for (int i = 0; i < BOARD_HEIGHT; i++) {
    	                for (int j = 0; j < BOARD_WIDTH; j++) {
    	                    super.bind(board[i][j]);
    	                }
    	            }
    	        }

    	        @Override
    	        protected String computeValue() {

    	            if (winner.get() == Owner.FIRST) {
    	                return "Game over. Le gagnant est le premier joueur.";
    	            }

    	            if (winner.get() == Owner.SECOND) {
    	                return "Game over. Le gagnant est le second joueur.";
    	            }

    	            if (noMoreMoves()) {
    	                return "Game over. Match nul.";
    	            }

    	            return "";
    	        }
    	    };

    }

    // -------------------------
    // DÉTECTION DES LIGNES GAGNANTES
    // -------------------------

    private void checkWinner() {

        // Réinitialiser les cases gagnantes
        for(int i = 0; i < BOARD_HEIGHT; i++){
            for(int j = 0; j < BOARD_WIDTH; j++){
                winningBoard[i][j].set(false);
            }
        }

        // Vérifier lignes
        for(int i = 0; i < 3; i++){
            if(board[i][0].get() != Owner.NONE &&
               board[i][0].get() == board[i][1].get() &&
               board[i][1].get() == board[i][2].get()){

                winner.set(board[i][0].get());
                winningBoard[i][0].set(true);
                winningBoard[i][1].set(true);
                winningBoard[i][2].set(true);
                return;
            }
        }

        // Vérifier colonnes
        for(int j = 0; j < 3; j++){
            if(board[0][j].get() != Owner.NONE &&
               board[0][j].get() == board[1][j].get() &&
               board[1][j].get() == board[2][j].get()){

                winner.set(board[0][j].get());
                winningBoard[0][j].set(true);
                winningBoard[1][j].set(true);
                winningBoard[2][j].set(true);
                return;
            }
        }

        // Diagonale principale
        if(board[0][0].get() != Owner.NONE &&
           board[0][0].get() == board[1][1].get() &&
           board[1][1].get() == board[2][2].get()){

            winner.set(board[0][0].get());
            winningBoard[0][0].set(true);
            winningBoard[1][1].set(true);
            winningBoard[2][2].set(true);
            return;
        }

        // Diagonale secondaire
        if(board[0][2].get() != Owner.NONE &&
           board[0][2].get() == board[1][1].get() &&
           board[1][1].get() == board[2][0].get()){

            winner.set(board[0][2].get());
            winningBoard[0][2].set(true);
            winningBoard[1][1].set(true);
            winningBoard[2][0].set(true);
        }
    }
    public BooleanBinding legalMove(int row, int column) {
        return board[row][column].isEqualTo(Owner.NONE)
                .and(winner.isEqualTo(Owner.NONE));
    }

}
