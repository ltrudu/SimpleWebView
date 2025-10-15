package com.zebra.intentreceivetest;

public class Constants {

    public static final String TEST_INTENT_URI = "intent://www.immersivewebview.com/applinks/?DATA=H4slAAAAAAAAA21S2Y6iQBT9mvalA6EA57JGkVde8XJzQyreRdcQy811Lk7Kuq9sPBn7Q6-mUSdOGgJyuLi-vZFQ9vsk-CQEDprhrhg9m3bfxfaEjS95AW_FIUOESTWNyfOAogSKEymWWexN20cKdkxLgnGSj2_CN.XXwaIsueWUBSJPUtxKrh79DFhxqGtjRFBFQQ9ggKvPOYHTzCo89nZoCZoog5eRFUnTdDIVTIrNVPFxr8jNUxe2yxUo9zMt9gd3UHPtyl5kWN8whoJX7oCB13HKUOEdPu5jvNlmsXoEUT7nxZdHGU9Pdec6yhijX_s1Rf6qlSOdcdFIRtKxGjOrTfsPz2ze1ha6HK27kf1c0x6dzdjY4fx0O_rktO-5pnH4VLlesCI2V2zaJjNI_DAVtZwfZo-IvPB7808ORV8KOL736sJh_FZB2MJ0an7nNBkfdZ";

    public static final int COUNTDOWN_IN_SECONDS = 5;

    public static final String SHARED_PREFERENCES_NAME = "intentreceivertest";
    public static final String SHARED_PREFERENCES_COUNTDOWN = "countdown";
    public static final Boolean SHARED_PREFERENCES_COUNTDOWN_DEFAULT = false;

    public static final String SHARED_PREFERENCES_RESULTS = "results";
    public static final String SHARED_PREFERENCES_RESULTS_DEFAULT = "";
    public static final int SHARED_PREFERENCES_RESULTS_MAX_LENGTH = 50000;

    // Query names for intent url
    public static final String QUERY_DATA = "DATA";
    public static final String QUERY_CALLBACK_URL = "CALLBACK_APP_URL";
    public static final String QUERY_URI = "URL";

    // Intent extra keys for zebradata scheme
    public static final String INTENT_EXTRA_STRING = "extra_string";
    public static final String INTENT_EXTRA_INTEGER = "extra_integer";
    public static final String INTENT_EXTRA_BOOLEAN = "extra_boolean";

    // Zebradata scheme identifier
    public static final String ZEBRADATA_SCHEME = "zebradata";

}
