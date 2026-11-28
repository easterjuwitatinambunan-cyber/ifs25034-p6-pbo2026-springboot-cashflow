package org.delcom.ifs25034springbootcashflow.adapter.presenter;

import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format teks/uang untuk tampilan. Contoh: Rp 1,000,000.00 */
public class FinancePresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    public String formatMoney(long amount) {
        return String.format(Locale.US, "Rp %,.2f", BigDecimal.valueOf(amount));
    }

    public String formatTransaction(Transaction t) {
        return "[" + t.getId() + "] " + t.getDescription() + " | " + formatMoney(t.getAmount())
                + " | [" + t.getType().label() + "]";
    }

    public String formatBalance(long balance) {
        return "Saldo: " + formatMoney(balance);
    }

    public String formatDate(LocalDateTime dateTime) {
        return DATE_FORMAT.format(dateTime);
    }

    public String addedMessage(Transaction t) {
        return t.getType().label() + " " + formatMoney(t.getAmount()) + " berhasil dicatat";
    }
}
