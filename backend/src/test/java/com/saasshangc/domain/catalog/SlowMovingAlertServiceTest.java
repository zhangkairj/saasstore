package com.saasshangc.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.saasshangc.application.inventory.SlowMovingAlertService;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.ProductMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class SlowMovingAlertServiceTest {

  @Test
  void delegatesToMapperWithConfiguredDays() {
    ProductMapper productMapper = mock(ProductMapper.class);
    SlowMovingAlertService service = new SlowMovingAlertService(productMapper, 30);
    when(productMapper.findSlowMovingProductIds(1L, 30)).thenReturn(List.of(9L, 10L));
    assertThat(service.findSlowMovingProductIds(1L)).containsExactly(9L, 10L);
    assertThat(service.slowMovingDays()).isEqualTo(30);
  }
}