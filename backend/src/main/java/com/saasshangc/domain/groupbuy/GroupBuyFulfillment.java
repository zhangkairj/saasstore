package com.saasshangc.domain.groupbuy;

import java.util.HashMap;
import java.util.Map;

/** 拼单成手判定：按尺码目标与实际参与数量比较。 */
public final class GroupBuyFulfillment {

  private GroupBuyFulfillment() {}

  public static boolean isFulfilled(Map<String, Integer> targetPerSize, Map<String, Integer> actualPerSize) {
    for (Map.Entry<String, Integer> entry : targetPerSize.entrySet()) {
      int have = actualPerSize.getOrDefault(entry.getKey(), 0);
      if (have < entry.getValue()) {
        return false;
      }
    }
    return true;
  }

  public static Map<String, Integer> gapPerSize(
      Map<String, Integer> targetPerSize, Map<String, Integer> actualPerSize) {
    Map<String, Integer> gap = new HashMap<>();
    for (Map.Entry<String, Integer> entry : targetPerSize.entrySet()) {
      int need = Math.max(0, entry.getValue() - actualPerSize.getOrDefault(entry.getKey(), 0));
      if (need > 0) {
        gap.put(entry.getKey(), need);
      }
    }
    return gap;
  }
}