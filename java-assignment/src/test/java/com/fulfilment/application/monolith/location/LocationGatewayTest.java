package com.fulfilment.application.monolith.location;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LocationGatewayTest {

  private final LocationGateway gateway = new LocationGateway();

  @Test void resolvesExistingLocation() {
    assertEquals("ZWOLLE-001", gateway.resolveByIdentifier("ZWOLLE-001").identification);
  }

  @Test void resolvesCaseInsensitivelyAndTrimsInput() {
    assertEquals("AMSTERDAM-001", gateway.resolveByIdentifier(" amsterdam-001 ").identification);
  }

  @Test void returnsNullForUnknownOrBlankIdentifier() {
    assertNull(gateway.resolveByIdentifier("UNKNOWN"));
    assertNull(gateway.resolveByIdentifier(" "));
    assertNull(gateway.resolveByIdentifier(null));
  }
}
