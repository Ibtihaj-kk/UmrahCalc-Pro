package com.umrahcalc.pro.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.umrahcalc.pro.data.local.AppTypeConverters;
import com.umrahcalc.pro.data.model.CalculatedCosts;
import com.umrahcalc.pro.data.model.CustomerDetails;
import com.umrahcalc.pro.data.model.HotelLineItem;
import com.umrahcalc.pro.data.model.MarginType;
import com.umrahcalc.pro.data.model.Quote;
import com.umrahcalc.pro.data.model.QuoteStatus;
import com.umrahcalc.pro.data.model.TransportLineItem;
import com.umrahcalc.pro.data.model.TravelDates;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalStateException;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class QuotesDao_Impl implements QuotesDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Quote> __insertionAdapterOfQuote;

  private final AppTypeConverters __appTypeConverters = new AppTypeConverters();

  private final EntityDeletionOrUpdateAdapter<Quote> __deletionAdapterOfQuote;

  private final EntityDeletionOrUpdateAdapter<Quote> __updateAdapterOfQuote;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfDeleteQuoteAndSnapshots;

  public QuotesDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuote = new EntityInsertionAdapter<Quote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `quotes` (`id`,`versionNumber`,`parentQuoteId`,`status`,`expiryDate`,`agentMarginType`,`agentMarginValue`,`pax`,`sarRate`,`hotelsMakkah`,`hotelsMadinah`,`transports`,`ticketPkr`,`visaSar`,`ziyaratSar`,`createdAt`,`updatedAt`,`acceptedAt`,`customer_name`,`customer_phone`,`customer_email`,`customer_notes`,`dates_departureDate`,`dates_arrivalDate`,`calculated_totalSar`,`calculated_totalPkr`,`calculated_perPersonPkr`,`calculated_agentFinalPricePkr`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Quote entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getVersionNumber());
        if (entity.getParentQuoteId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getParentQuoteId());
        }
        final String _tmp = __appTypeConverters.fromQuoteStatus(entity.getStatus());
        if (_tmp == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, _tmp);
        }
        if (entity.getExpiryDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getExpiryDate());
        }
        final String _tmp_1 = __appTypeConverters.fromMarginType(entity.getAgentMarginType());
        if (_tmp_1 == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, _tmp_1);
        }
        final String _tmp_2 = __appTypeConverters.fromBigDecimal(entity.getAgentMarginValue());
        if (_tmp_2 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_2);
        }
        statement.bindLong(8, entity.getPax());
        final String _tmp_3 = __appTypeConverters.fromBigDecimal(entity.getSarRate());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        final String _tmp_4 = __appTypeConverters.fromHotels(entity.getHotelsMakkah());
        if (_tmp_4 == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, _tmp_4);
        }
        final String _tmp_5 = __appTypeConverters.fromHotels(entity.getHotelsMadinah());
        if (_tmp_5 == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, _tmp_5);
        }
        final String _tmp_6 = __appTypeConverters.fromTransports(entity.getTransports());
        if (_tmp_6 == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp_6);
        }
        final String _tmp_7 = __appTypeConverters.fromBigDecimal(entity.getTicketPkr());
        if (_tmp_7 == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, _tmp_7);
        }
        final String _tmp_8 = __appTypeConverters.fromBigDecimal(entity.getVisaSar());
        if (_tmp_8 == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, _tmp_8);
        }
        final String _tmp_9 = __appTypeConverters.fromBigDecimal(entity.getZiyaratSar());
        if (_tmp_9 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_9);
        }
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
        if (entity.getAcceptedAt() == null) {
          statement.bindNull(18);
        } else {
          statement.bindLong(18, entity.getAcceptedAt());
        }
        final CustomerDetails _tmpCustomer = entity.getCustomer();
        statement.bindString(19, _tmpCustomer.getName());
        if (_tmpCustomer.getPhone() == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, _tmpCustomer.getPhone());
        }
        if (_tmpCustomer.getEmail() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, _tmpCustomer.getEmail());
        }
        if (_tmpCustomer.getNotes() == null) {
          statement.bindNull(22);
        } else {
          statement.bindString(22, _tmpCustomer.getNotes());
        }
        final TravelDates _tmpDates = entity.getDates();
        statement.bindLong(23, _tmpDates.getDepartureDate());
        statement.bindLong(24, _tmpDates.getArrivalDate());
        final CalculatedCosts _tmpCalculatedCosts = entity.getCalculatedCosts();
        final String _tmp_10 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getTotalSar());
        if (_tmp_10 == null) {
          statement.bindNull(25);
        } else {
          statement.bindString(25, _tmp_10);
        }
        final String _tmp_11 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getTotalPkr());
        if (_tmp_11 == null) {
          statement.bindNull(26);
        } else {
          statement.bindString(26, _tmp_11);
        }
        final String _tmp_12 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getPerPersonPkr());
        if (_tmp_12 == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, _tmp_12);
        }
        final String _tmp_13 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getAgentFinalPricePkr());
        if (_tmp_13 == null) {
          statement.bindNull(28);
        } else {
          statement.bindString(28, _tmp_13);
        }
      }
    };
    this.__deletionAdapterOfQuote = new EntityDeletionOrUpdateAdapter<Quote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `quotes` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Quote entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__updateAdapterOfQuote = new EntityDeletionOrUpdateAdapter<Quote>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `quotes` SET `id` = ?,`versionNumber` = ?,`parentQuoteId` = ?,`status` = ?,`expiryDate` = ?,`agentMarginType` = ?,`agentMarginValue` = ?,`pax` = ?,`sarRate` = ?,`hotelsMakkah` = ?,`hotelsMadinah` = ?,`transports` = ?,`ticketPkr` = ?,`visaSar` = ?,`ziyaratSar` = ?,`createdAt` = ?,`updatedAt` = ?,`acceptedAt` = ?,`customer_name` = ?,`customer_phone` = ?,`customer_email` = ?,`customer_notes` = ?,`dates_departureDate` = ?,`dates_arrivalDate` = ?,`calculated_totalSar` = ?,`calculated_totalPkr` = ?,`calculated_perPersonPkr` = ?,`calculated_agentFinalPricePkr` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Quote entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getVersionNumber());
        if (entity.getParentQuoteId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getParentQuoteId());
        }
        final String _tmp = __appTypeConverters.fromQuoteStatus(entity.getStatus());
        if (_tmp == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, _tmp);
        }
        if (entity.getExpiryDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getExpiryDate());
        }
        final String _tmp_1 = __appTypeConverters.fromMarginType(entity.getAgentMarginType());
        if (_tmp_1 == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, _tmp_1);
        }
        final String _tmp_2 = __appTypeConverters.fromBigDecimal(entity.getAgentMarginValue());
        if (_tmp_2 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_2);
        }
        statement.bindLong(8, entity.getPax());
        final String _tmp_3 = __appTypeConverters.fromBigDecimal(entity.getSarRate());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        final String _tmp_4 = __appTypeConverters.fromHotels(entity.getHotelsMakkah());
        if (_tmp_4 == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, _tmp_4);
        }
        final String _tmp_5 = __appTypeConverters.fromHotels(entity.getHotelsMadinah());
        if (_tmp_5 == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, _tmp_5);
        }
        final String _tmp_6 = __appTypeConverters.fromTransports(entity.getTransports());
        if (_tmp_6 == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp_6);
        }
        final String _tmp_7 = __appTypeConverters.fromBigDecimal(entity.getTicketPkr());
        if (_tmp_7 == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, _tmp_7);
        }
        final String _tmp_8 = __appTypeConverters.fromBigDecimal(entity.getVisaSar());
        if (_tmp_8 == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, _tmp_8);
        }
        final String _tmp_9 = __appTypeConverters.fromBigDecimal(entity.getZiyaratSar());
        if (_tmp_9 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_9);
        }
        statement.bindLong(16, entity.getCreatedAt());
        statement.bindLong(17, entity.getUpdatedAt());
        if (entity.getAcceptedAt() == null) {
          statement.bindNull(18);
        } else {
          statement.bindLong(18, entity.getAcceptedAt());
        }
        final CustomerDetails _tmpCustomer = entity.getCustomer();
        statement.bindString(19, _tmpCustomer.getName());
        if (_tmpCustomer.getPhone() == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, _tmpCustomer.getPhone());
        }
        if (_tmpCustomer.getEmail() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, _tmpCustomer.getEmail());
        }
        if (_tmpCustomer.getNotes() == null) {
          statement.bindNull(22);
        } else {
          statement.bindString(22, _tmpCustomer.getNotes());
        }
        final TravelDates _tmpDates = entity.getDates();
        statement.bindLong(23, _tmpDates.getDepartureDate());
        statement.bindLong(24, _tmpDates.getArrivalDate());
        final CalculatedCosts _tmpCalculatedCosts = entity.getCalculatedCosts();
        final String _tmp_10 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getTotalSar());
        if (_tmp_10 == null) {
          statement.bindNull(25);
        } else {
          statement.bindString(25, _tmp_10);
        }
        final String _tmp_11 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getTotalPkr());
        if (_tmp_11 == null) {
          statement.bindNull(26);
        } else {
          statement.bindString(26, _tmp_11);
        }
        final String _tmp_12 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getPerPersonPkr());
        if (_tmp_12 == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, _tmp_12);
        }
        final String _tmp_13 = __appTypeConverters.fromBigDecimal(_tmpCalculatedCosts.getAgentFinalPricePkr());
        if (_tmp_13 == null) {
          statement.bindNull(28);
        } else {
          statement.bindString(28, _tmp_13);
        }
        statement.bindString(29, entity.getId());
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE quotes SET status = ?, updatedAt = ?, acceptedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteQuoteAndSnapshots = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quotes WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Quote quote, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuote.insert(quote);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Quote quote, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfQuote.handle(quote);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Quote quote, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuote.handle(quote);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final String quoteId, final QuoteStatus status, final long updatedAt,
      final Long acceptedAt, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __appTypeConverters.fromQuoteStatus(status);
        if (_tmp == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        if (acceptedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, acceptedAt);
        }
        _argIndex = 4;
        _stmt.bindString(_argIndex, quoteId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteQuoteAndSnapshots(final String quoteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteQuoteAndSnapshots.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, quoteId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteQuoteAndSnapshots.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Quote>> getAllQuotes() {
    final String _sql = "SELECT * FROM quotes ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotes"}, new Callable<List<Quote>>() {
      @Override
      @NonNull
      public List<Quote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final List<Quote> _result = new ArrayList<Quote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Quote _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _item = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Quote>> getQuotesByStatus(final QuoteStatus status) {
    final String _sql = "SELECT * FROM quotes WHERE status = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __appTypeConverters.fromQuoteStatus(status);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotes"}, new Callable<List<Quote>>() {
      @Override
      @NonNull
      public List<Quote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final List<Quote> _result = new ArrayList<Quote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Quote _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_2 = __appTypeConverters.toQuoteStatus(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_2;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_4 = __appTypeConverters.toMarginType(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_4;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_6 = __appTypeConverters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_6;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_8 = __appTypeConverters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_8;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_9;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_9 = null;
            } else {
              _tmp_9 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_10 = __appTypeConverters.toHotels(_tmp_9);
            if (_tmp_10 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_10;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_11;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_11 = null;
            } else {
              _tmp_11 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_12 = __appTypeConverters.toHotels(_tmp_11);
            if (_tmp_12 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_12;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_13;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_13 = null;
            } else {
              _tmp_13 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_14 = __appTypeConverters.toTransports(_tmp_13);
            if (_tmp_14 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_14;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_15;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_15 = null;
            } else {
              _tmp_15 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_16 = __appTypeConverters.toBigDecimal(_tmp_15);
            if (_tmp_16 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_16;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_17;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_17 = null;
            } else {
              _tmp_17 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_18 = __appTypeConverters.toBigDecimal(_tmp_17);
            if (_tmp_18 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_18;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_19;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_19 = null;
            } else {
              _tmp_19 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_20 = __appTypeConverters.toBigDecimal(_tmp_19);
            if (_tmp_20 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_20;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_21;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_21 = null;
            } else {
              _tmp_21 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_22 = __appTypeConverters.toBigDecimal(_tmp_21);
            if (_tmp_22 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_22;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_23;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_23 = null;
            } else {
              _tmp_23 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_24 = __appTypeConverters.toBigDecimal(_tmp_23);
            if (_tmp_24 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_24;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_25;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_25 = null;
            } else {
              _tmp_25 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_26 = __appTypeConverters.toBigDecimal(_tmp_25);
            if (_tmp_26 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_26;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_27;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_27 = null;
            } else {
              _tmp_27 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_28 = __appTypeConverters.toBigDecimal(_tmp_27);
            if (_tmp_28 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_28;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _item = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Quote> getQuoteById(final String quoteId) {
    final String _sql = "SELECT * FROM quotes WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotes"}, new Callable<Quote>() {
      @Override
      @Nullable
      public Quote call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final Quote _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _result = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getQuoteByIdOnce(final String quoteId,
      final Continuation<? super Quote> $completion) {
    final String _sql = "SELECT * FROM quotes WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Quote>() {
      @Override
      @Nullable
      public Quote call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final Quote _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _result = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getQuoteByIdAndVersion(final String quoteId, final int versionNumber,
      final Continuation<? super Quote> $completion) {
    final String _sql = "SELECT * FROM quotes WHERE id = ? AND versionNumber = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, versionNumber);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Quote>() {
      @Override
      @Nullable
      public Quote call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final Quote _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _result = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getExpiredQuotes(final long now,
      final Continuation<? super List<Quote>> $completion) {
    final String _sql = "SELECT * FROM quotes WHERE expiryDate IS NOT NULL AND expiryDate < ? AND status = 'SENT' ORDER BY expiryDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, now);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Quote>>() {
      @Override
      @NonNull
      public List<Quote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final List<Quote> _result = new ArrayList<Quote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Quote _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _item = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllQuotesOnce(final Continuation<? super List<Quote>> $completion) {
    final String _sql = "SELECT * FROM quotes ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Quote>>() {
      @Override
      @NonNull
      public List<Quote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final List<Quote> _result = new ArrayList<Quote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Quote _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _item = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAcceptedQuotesForProfit(final long periodStart, final long periodEnd,
      final Continuation<? super List<Quote>> $completion) {
    final String _sql = "SELECT * FROM quotes WHERE (status = 'ACCEPTED' OR status = 'BOOKED') AND acceptedAt IS NOT NULL AND acceptedAt BETWEEN ? AND ? ORDER BY acceptedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, periodStart);
    _argIndex = 2;
    _statement.bindLong(_argIndex, periodEnd);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Quote>>() {
      @Override
      @NonNull
      public List<Quote> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfParentQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "parentQuoteId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfAgentMarginType = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginType");
          final int _cursorIndexOfAgentMarginValue = CursorUtil.getColumnIndexOrThrow(_cursor, "agentMarginValue");
          final int _cursorIndexOfPax = CursorUtil.getColumnIndexOrThrow(_cursor, "pax");
          final int _cursorIndexOfSarRate = CursorUtil.getColumnIndexOrThrow(_cursor, "sarRate");
          final int _cursorIndexOfHotelsMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMakkah");
          final int _cursorIndexOfHotelsMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelsMadinah");
          final int _cursorIndexOfTransports = CursorUtil.getColumnIndexOrThrow(_cursor, "transports");
          final int _cursorIndexOfTicketPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "ticketPkr");
          final int _cursorIndexOfVisaSar = CursorUtil.getColumnIndexOrThrow(_cursor, "visaSar");
          final int _cursorIndexOfZiyaratSar = CursorUtil.getColumnIndexOrThrow(_cursor, "ziyaratSar");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfAcceptedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "acceptedAt");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_email");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "customer_notes");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dates_arrivalDate");
          final int _cursorIndexOfTotalSar = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalSar");
          final int _cursorIndexOfTotalPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_totalPkr");
          final int _cursorIndexOfPerPersonPkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_perPersonPkr");
          final int _cursorIndexOfAgentFinalPricePkr = CursorUtil.getColumnIndexOrThrow(_cursor, "calculated_agentFinalPricePkr");
          final List<Quote> _result = new ArrayList<Quote>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Quote _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpParentQuoteId;
            if (_cursor.isNull(_cursorIndexOfParentQuoteId)) {
              _tmpParentQuoteId = null;
            } else {
              _tmpParentQuoteId = _cursor.getString(_cursorIndexOfParentQuoteId);
            }
            final QuoteStatus _tmpStatus;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStatus);
            }
            final QuoteStatus _tmp_1 = __appTypeConverters.toQuoteStatus(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.QuoteStatus', but it was NULL.");
            } else {
              _tmpStatus = _tmp_1;
            }
            final Long _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getLong(_cursorIndexOfExpiryDate);
            }
            final MarginType _tmpAgentMarginType;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfAgentMarginType)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfAgentMarginType);
            }
            final MarginType _tmp_3 = __appTypeConverters.toMarginType(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.umrahcalc.pro.data.model.MarginType', but it was NULL.");
            } else {
              _tmpAgentMarginType = _tmp_3;
            }
            final BigDecimal _tmpAgentMarginValue;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfAgentMarginValue)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfAgentMarginValue);
            }
            final BigDecimal _tmp_5 = __appTypeConverters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentMarginValue = _tmp_5;
            }
            final int _tmpPax;
            _tmpPax = _cursor.getInt(_cursorIndexOfPax);
            final BigDecimal _tmpSarRate;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfSarRate)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfSarRate);
            }
            final BigDecimal _tmp_7 = __appTypeConverters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpSarRate = _tmp_7;
            }
            final List<HotelLineItem> _tmpHotelsMakkah;
            final String _tmp_8;
            if (_cursor.isNull(_cursorIndexOfHotelsMakkah)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getString(_cursorIndexOfHotelsMakkah);
            }
            final List<HotelLineItem> _tmp_9 = __appTypeConverters.toHotels(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMakkah = _tmp_9;
            }
            final List<HotelLineItem> _tmpHotelsMadinah;
            final String _tmp_10;
            if (_cursor.isNull(_cursorIndexOfHotelsMadinah)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getString(_cursorIndexOfHotelsMadinah);
            }
            final List<HotelLineItem> _tmp_11 = __appTypeConverters.toHotels(_tmp_10);
            if (_tmp_11 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.HotelLineItem>', but it was NULL.");
            } else {
              _tmpHotelsMadinah = _tmp_11;
            }
            final List<TransportLineItem> _tmpTransports;
            final String _tmp_12;
            if (_cursor.isNull(_cursorIndexOfTransports)) {
              _tmp_12 = null;
            } else {
              _tmp_12 = _cursor.getString(_cursorIndexOfTransports);
            }
            final List<TransportLineItem> _tmp_13 = __appTypeConverters.toTransports(_tmp_12);
            if (_tmp_13 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.List<com.umrahcalc.pro.data.model.TransportLineItem>', but it was NULL.");
            } else {
              _tmpTransports = _tmp_13;
            }
            final BigDecimal _tmpTicketPkr;
            final String _tmp_14;
            if (_cursor.isNull(_cursorIndexOfTicketPkr)) {
              _tmp_14 = null;
            } else {
              _tmp_14 = _cursor.getString(_cursorIndexOfTicketPkr);
            }
            final BigDecimal _tmp_15 = __appTypeConverters.toBigDecimal(_tmp_14);
            if (_tmp_15 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTicketPkr = _tmp_15;
            }
            final BigDecimal _tmpVisaSar;
            final String _tmp_16;
            if (_cursor.isNull(_cursorIndexOfVisaSar)) {
              _tmp_16 = null;
            } else {
              _tmp_16 = _cursor.getString(_cursorIndexOfVisaSar);
            }
            final BigDecimal _tmp_17 = __appTypeConverters.toBigDecimal(_tmp_16);
            if (_tmp_17 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpVisaSar = _tmp_17;
            }
            final BigDecimal _tmpZiyaratSar;
            final String _tmp_18;
            if (_cursor.isNull(_cursorIndexOfZiyaratSar)) {
              _tmp_18 = null;
            } else {
              _tmp_18 = _cursor.getString(_cursorIndexOfZiyaratSar);
            }
            final BigDecimal _tmp_19 = __appTypeConverters.toBigDecimal(_tmp_18);
            if (_tmp_19 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpZiyaratSar = _tmp_19;
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpAcceptedAt;
            if (_cursor.isNull(_cursorIndexOfAcceptedAt)) {
              _tmpAcceptedAt = null;
            } else {
              _tmpAcceptedAt = _cursor.getLong(_cursorIndexOfAcceptedAt);
            }
            final CustomerDetails _tmpCustomer;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            _tmpCustomer = new CustomerDetails(_tmpName,_tmpPhone,_tmpEmail,_tmpNotes);
            final TravelDates _tmpDates;
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            _tmpDates = new TravelDates(_tmpDepartureDate,_tmpArrivalDate);
            final CalculatedCosts _tmpCalculatedCosts;
            final BigDecimal _tmpTotalSar;
            final String _tmp_20;
            if (_cursor.isNull(_cursorIndexOfTotalSar)) {
              _tmp_20 = null;
            } else {
              _tmp_20 = _cursor.getString(_cursorIndexOfTotalSar);
            }
            final BigDecimal _tmp_21 = __appTypeConverters.toBigDecimal(_tmp_20);
            if (_tmp_21 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalSar = _tmp_21;
            }
            final BigDecimal _tmpTotalPkr;
            final String _tmp_22;
            if (_cursor.isNull(_cursorIndexOfTotalPkr)) {
              _tmp_22 = null;
            } else {
              _tmp_22 = _cursor.getString(_cursorIndexOfTotalPkr);
            }
            final BigDecimal _tmp_23 = __appTypeConverters.toBigDecimal(_tmp_22);
            if (_tmp_23 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpTotalPkr = _tmp_23;
            }
            final BigDecimal _tmpPerPersonPkr;
            final String _tmp_24;
            if (_cursor.isNull(_cursorIndexOfPerPersonPkr)) {
              _tmp_24 = null;
            } else {
              _tmp_24 = _cursor.getString(_cursorIndexOfPerPersonPkr);
            }
            final BigDecimal _tmp_25 = __appTypeConverters.toBigDecimal(_tmp_24);
            if (_tmp_25 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPerPersonPkr = _tmp_25;
            }
            final BigDecimal _tmpAgentFinalPricePkr;
            final String _tmp_26;
            if (_cursor.isNull(_cursorIndexOfAgentFinalPricePkr)) {
              _tmp_26 = null;
            } else {
              _tmp_26 = _cursor.getString(_cursorIndexOfAgentFinalPricePkr);
            }
            final BigDecimal _tmp_27 = __appTypeConverters.toBigDecimal(_tmp_26);
            if (_tmp_27 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAgentFinalPricePkr = _tmp_27;
            }
            _tmpCalculatedCosts = new CalculatedCosts(_tmpTotalSar,_tmpTotalPkr,_tmpPerPersonPkr,_tmpAgentFinalPricePkr);
            _item = new Quote(_tmpId,_tmpVersionNumber,_tmpParentQuoteId,_tmpStatus,_tmpExpiryDate,_tmpAgentMarginType,_tmpAgentMarginValue,_tmpCustomer,_tmpPax,_tmpSarRate,_tmpDates,_tmpHotelsMakkah,_tmpHotelsMadinah,_tmpTransports,_tmpTicketPkr,_tmpVisaSar,_tmpZiyaratSar,_tmpCalculatedCosts,_tmpCreatedAt,_tmpUpdatedAt,_tmpAcceptedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
