package view;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.text.DefaultFormatter;

public class DateLabelFormatter extends DefaultFormatter {

    private final String pattern = "yyyy-MM-dd";
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(pattern);

    @Override
    public Object stringToValue(String text) throws ParseException {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text, dateFormatter);
        } catch (Exception e) {
            throw new ParseException("Invalid date format, use " + pattern, 0);
        }
    }

    @Override
    public String valueToString(Object value) throws ParseException {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).format(dateFormatter);
        }
        return value.toString();
    }
}
