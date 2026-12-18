package com.saasshangc.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void addsAndSubtractsInFen() {
    Money a = Money.ofFen(100);
    Money b = Money.ofFen(40);
    assertThat(a.subtract(b).fen()).isEqualTo(60);
    assertThat(a.add(b).fen()).isEqualTo(140);
  }
}