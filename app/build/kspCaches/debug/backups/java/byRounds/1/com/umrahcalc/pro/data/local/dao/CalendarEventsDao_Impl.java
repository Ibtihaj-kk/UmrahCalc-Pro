package com.umrahcalc.pro.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.umrahcalc.pro.data.model.CalendarEvent;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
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
public final class CalendarEventsDao_Impl implements CalendarEventsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CalendarEvent> __insertionAdapterOfCalendarEvent;

  private final EntityDeletionOrUpdateAdapter<CalendarEvent> __deletionAdapterOfCalendarEvent;

  private final EntityDeletionOrUpdateAdapter<CalendarEvent> __updateAdapterOfCalendarEvent;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByQuoteId;

  public CalendarEventsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCalendarEvent = new EntityInsertionAdapter<CalendarEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `calendar_events` (`id`,`quoteId`,`customerName`,`departureDate`,`arrivalDate`,`durationMakkah`,`durationMadinah`,`hotelNames`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CalendarEvent entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getQuoteId());
        statement.bindString(3, entity.getCustomerName());
        statement.bindLong(4, entity.getDepartureDate());
        statement.bindLong(5, entity.getArrivalDate());
        statement.bindLong(6, entity.getDurationMakkah());
        statement.bindLong(7, entity.getDurationMadinah());
        statement.bindString(8, entity.getHotelNames());
      }
    };
    this.__deletionAdapterOfCalendarEvent = new EntityDeletionOrUpdateAdapter<CalendarEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `calendar_events` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CalendarEvent entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__updateAdapterOfCalendarEvent = new EntityDeletionOrUpdateAdapter<CalendarEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `calendar_events` SET `id` = ?,`quoteId` = ?,`customerName` = ?,`departureDate` = ?,`arrivalDate` = ?,`durationMakkah` = ?,`durationMadinah` = ?,`hotelNames` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CalendarEvent entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getQuoteId());
        statement.bindString(3, entity.getCustomerName());
        statement.bindLong(4, entity.getDepartureDate());
        statement.bindLong(5, entity.getArrivalDate());
        statement.bindLong(6, entity.getDurationMakkah());
        statement.bindLong(7, entity.getDurationMadinah());
        statement.bindString(8, entity.getHotelNames());
        statement.bindString(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteByQuoteId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM calendar_events WHERE quoteId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrReplace(final CalendarEvent event,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCalendarEvent.insert(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final CalendarEvent event, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfCalendarEvent.handle(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final CalendarEvent event, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCalendarEvent.handle(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByQuoteId(final String quoteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByQuoteId.acquire();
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
          __preparedStmtOfDeleteByQuoteId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CalendarEvent>> getEventsByDateRange(final long start, final long end) {
    final String _sql = "SELECT * FROM calendar_events WHERE departureDate BETWEEN ? AND ? ORDER BY departureDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, start);
    _argIndex = 2;
    _statement.bindLong(_argIndex, end);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"calendar_events"}, new Callable<List<CalendarEvent>>() {
      @Override
      @NonNull
      public List<CalendarEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteId");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "arrivalDate");
          final int _cursorIndexOfDurationMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMakkah");
          final int _cursorIndexOfDurationMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMadinah");
          final int _cursorIndexOfHotelNames = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelNames");
          final List<CalendarEvent> _result = new ArrayList<CalendarEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CalendarEvent _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpQuoteId;
            _tmpQuoteId = _cursor.getString(_cursorIndexOfQuoteId);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            final int _tmpDurationMakkah;
            _tmpDurationMakkah = _cursor.getInt(_cursorIndexOfDurationMakkah);
            final int _tmpDurationMadinah;
            _tmpDurationMadinah = _cursor.getInt(_cursorIndexOfDurationMadinah);
            final String _tmpHotelNames;
            _tmpHotelNames = _cursor.getString(_cursorIndexOfHotelNames);
            _item = new CalendarEvent(_tmpId,_tmpQuoteId,_tmpCustomerName,_tmpDepartureDate,_tmpArrivalDate,_tmpDurationMakkah,_tmpDurationMadinah,_tmpHotelNames);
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
  public Flow<List<CalendarEvent>> getEventsByMonth(final int year, final int month) {
    final String _sql = "SELECT * FROM calendar_events WHERE CAST(strftime('%Y', departureDate / 1000, 'unixepoch') AS INTEGER) = ? AND CAST(strftime('%m', departureDate / 1000, 'unixepoch') AS INTEGER) = ? ORDER BY departureDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, year);
    _argIndex = 2;
    _statement.bindLong(_argIndex, month);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"calendar_events"}, new Callable<List<CalendarEvent>>() {
      @Override
      @NonNull
      public List<CalendarEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteId");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfDepartureDate = CursorUtil.getColumnIndexOrThrow(_cursor, "departureDate");
          final int _cursorIndexOfArrivalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "arrivalDate");
          final int _cursorIndexOfDurationMakkah = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMakkah");
          final int _cursorIndexOfDurationMadinah = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMadinah");
          final int _cursorIndexOfHotelNames = CursorUtil.getColumnIndexOrThrow(_cursor, "hotelNames");
          final List<CalendarEvent> _result = new ArrayList<CalendarEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CalendarEvent _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpQuoteId;
            _tmpQuoteId = _cursor.getString(_cursorIndexOfQuoteId);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final long _tmpDepartureDate;
            _tmpDepartureDate = _cursor.getLong(_cursorIndexOfDepartureDate);
            final long _tmpArrivalDate;
            _tmpArrivalDate = _cursor.getLong(_cursorIndexOfArrivalDate);
            final int _tmpDurationMakkah;
            _tmpDurationMakkah = _cursor.getInt(_cursorIndexOfDurationMakkah);
            final int _tmpDurationMadinah;
            _tmpDurationMadinah = _cursor.getInt(_cursorIndexOfDurationMadinah);
            final String _tmpHotelNames;
            _tmpHotelNames = _cursor.getString(_cursorIndexOfHotelNames);
            _item = new CalendarEvent(_tmpId,_tmpQuoteId,_tmpCustomerName,_tmpDepartureDate,_tmpArrivalDate,_tmpDurationMakkah,_tmpDurationMadinah,_tmpHotelNames);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
