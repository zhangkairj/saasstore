package com.saasshangc.domain.shared;

import java.util.Objects;

/** 金额（分），禁止浮点语义。 */
public final class Money {

  private final long fen;

  private Money(long fen) {
    this.fen = fen;
  }

  public static Money ofFen(long fen) {
    return new Money(fen);
  }

  public long fen() {
    return fen;
  }

  public Money add(Money other) {
    return new Money(Math.addExact(fen, other.fen));
  }

  public Money subtract(Money other) {
    return new Money(Math.subtractExact(fen, other.fen));
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Money money)) {
      return false;
    }
    return fen == money.fen;
  }

  @Override
  public int hashCode() {
    return Objects.hash(fen);
  }
}