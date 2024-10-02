package game;

import java.util.function.Supplier;

public class GameState {
  // entry function?
  public Supplier<Boolean> entrySupplier_;

  // loop function?
  public Supplier<Boolean> bodySupplier_;

  // exit function?
  public Supplier<Boolean> exitSupplier_;

  public GameState() {
  }

  public GameState(Supplier<Boolean> entry, Supplier<Boolean> body, Supplier<Boolean> exit) {
    entrySupplier_ = entry;
    bodySupplier_ = body;
    exitSupplier_ = exit;
  }
}
