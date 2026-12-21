package it.gov.pagopa.payhub.activities.utils;

import java.time.ZoneId;
import java.util.TimeZone;

public class Constants {

  public static final ZoneId ZONEID = ZoneId.of("Europe/Rome");
  public static final TimeZone DEFAULT_TIMEZONE = TimeZone.getTimeZone(ZONEID);

  private Constants(){}


}

