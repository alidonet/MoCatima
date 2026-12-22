package protect.card_locker.importexport;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import protect.card_locker.DBHelper;
import protect.card_locker.LoyaltyCard;

/** Import-only matching: compare the card number and store name exactly, including leading zeroes. */
final class ImportedCardMatcher {
    private ImportedCardMatcher() {}

    static LoyaltyCard find(Context context, SQLiteDatabase database, LoyaltyCard card) {
        if (card.cardId == null || card.cardId.trim().isEmpty()) return null;
        LoyaltyCard original = DBHelper.getLoyaltyCard(context, database, card.id);
        if (original != null && card.cardId.equals(original.cardId) && java.util.Objects.equals(card.store, original.store)) return original;
        try (Cursor cursor = database.query(DBHelper.LoyaltyCardDbIds.TABLE,
                new String[]{DBHelper.LoyaltyCardDbIds.ID},
                DBHelper.LoyaltyCardDbIds.CARD_ID + " = ? COLLATE BINARY AND " + DBHelper.LoyaltyCardDbIds.STORE + " = ? COLLATE BINARY",
                new String[]{card.cardId, card.store}, null, null, DBHelper.LoyaltyCardDbIds.ID + " ASC", "1")) {
            return cursor.moveToFirst()
                    ? DBHelper.getLoyaltyCard(context, database, cursor.getInt(0)) : null;
        }
    }

    static void update(Context context, SQLiteDatabase database, int id, LoyaltyCard card) {
        DBHelper.updateLoyaltyCard(database, context, id, card.store, card.note,
                card.validFrom, card.expiry, card.balance, card.balanceType, card.cardId,
                card.barcodeId, card.barcodeType, card.barcodeEncoding, card.headerColor,
                card.starStatus, card.lastUsed, card.archiveStatus);
    }
}
