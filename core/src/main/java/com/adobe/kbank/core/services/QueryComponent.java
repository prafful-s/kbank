package com.adobe.kbank.core.services;

import java.util.ArrayList;
import java.util.Map;

public interface QueryComponent {

    ArrayList<Map<String, String>> getEventsList (String parentPage, String limit, String oderBy);

}
