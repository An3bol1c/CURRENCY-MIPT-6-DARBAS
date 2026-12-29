package com.example.myapplication;

import android.util.Log;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class Parser {
    private static final String TAG = "Parser";

    public List<CurrencyRate> parseXml(String xml) {
        final List<CurrencyRate> rates = new ArrayList<>();
        Log.d(TAG, "XML parsing started");
        try {
            SAXParser saxParser = SAXParserFactory.newInstance().newSAXParser();
            DefaultHandler handler = new DefaultHandler() {
                @Override
                public void startElement(String uri, String localName, String qName,
                                         Attributes attributes) {
                    if (qName.equals("Cube") && attributes.getValue("currency") != null) {
                        String code = attributes.getValue("currency");
                        double rate = Double.parseDouble(attributes.getValue("rate"));
                        rates.add(new CurrencyRate(code, rate));
                    }
                }
            };
            saxParser.parse(new InputSource(new StringReader(xml)), handler);
            Log.d(TAG, "XML parsing finished, rates found: " + rates.size());
        } catch (Exception e) {
            Log.e(TAG, "XML parsing failed: " + e.getMessage());
        }
        return rates;
    }
}