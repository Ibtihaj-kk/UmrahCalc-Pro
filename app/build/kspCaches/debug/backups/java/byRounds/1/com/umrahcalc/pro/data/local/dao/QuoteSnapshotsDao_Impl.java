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
import com.umrahcalc.pro.data.model.QuoteSnapshot;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class QuoteSnapshotsDao_Impl implements QuoteSnapshotsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QuoteSnapshot> __insertionAdapterOfQuoteSnapshot;

  private final EntityDeletionOrUpdateAdapter<QuoteSnapshot> __deletionAdapterOfQuoteSnapshot;

  private final EntityDeletionOrUpdateAdapter<QuoteSnapshot> __updateAdapterOfQuoteSnapshot;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSnapshotsForQuote;

  public QuoteSnapshotsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuoteSnapshot = new EntityInsertionAdapter<QuoteSnapshot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `quote_snapshots` (`id`,`quoteId`,`versionNumber`,`snapshotData`,`createdAt`,`createdBy`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuoteSnapshot entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getQuoteId());
        statement.bindLong(3, entity.getVersionNumber());
        statement.bindString(4, entity.getSnapshotData());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindString(6, entity.getCreatedBy());
      }
    };
    this.__deletionAdapterOfQuoteSnapshot = new EntityDeletionOrUpdateAdapter<QuoteSnapshot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `quote_snapshots` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuoteSnapshot entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__updateAdapterOfQuoteSnapshot = new EntityDeletionOrUpdateAdapter<QuoteSnapshot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `quote_snapshots` SET `id` = ?,`quoteId` = ?,`versionNumber` = ?,`snapshotData` = ?,`createdAt` = ?,`createdBy` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuoteSnapshot entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getQuoteId());
        statement.bindLong(3, entity.getVersionNumber());
        statement.bindString(4, entity.getSnapshotData());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindString(6, entity.getCreatedBy());
        statement.bindString(7, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteSnapshotsForQuote = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quote_snapshots WHERE quoteId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final QuoteSnapshot snapshot, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuoteSnapshot.insert(snapshot);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final QuoteSnapshot snapshot, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfQuoteSnapshot.handle(snapshot);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final QuoteSnapshot snapshot, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuoteSnapshot.handle(snapshot);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSnapshotsForQuote(final String quoteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSnapshotsForQuote.acquire();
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
          __preparedStmtOfDeleteSnapshotsForQuote.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<QuoteSnapshot>> getSnapshotsByQuoteId(final String quoteId) {
    final String _sql = "SELECT * FROM quote_snapshots WHERE quoteId = ? ORDER BY versionNumber DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quote_snapshots"}, new Callable<List<QuoteSnapshot>>() {
      @Override
      @NonNull
      public List<QuoteSnapshot> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfSnapshotData = CursorUtil.getColumnIndexOrThrow(_cursor, "snapshotData");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final List<QuoteSnapshot> _result = new ArrayList<QuoteSnapshot>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuoteSnapshot _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpQuoteId;
            _tmpQuoteId = _cursor.getString(_cursorIndexOfQuoteId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpSnapshotData;
            _tmpSnapshotData = _cursor.getString(_cursorIndexOfSnapshotData);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            _item = new QuoteSnapshot(_tmpId,_tmpQuoteId,_tmpVersionNumber,_tmpSnapshotData,_tmpCreatedAt,_tmpCreatedBy);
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
  public Object getSnapshotByVersion(final String quoteId, final int versionNumber,
      final Continuation<? super QuoteSnapshot> $completion) {
    final String _sql = "SELECT * FROM quote_snapshots WHERE quoteId = ? AND versionNumber = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, versionNumber);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<QuoteSnapshot>() {
      @Override
      @Nullable
      public QuoteSnapshot call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfSnapshotData = CursorUtil.getColumnIndexOrThrow(_cursor, "snapshotData");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCreatedBy = CursorUtil.getColumnIndexOrThrow(_cursor, "createdBy");
          final QuoteSnapshot _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpQuoteId;
            _tmpQuoteId = _cursor.getString(_cursorIndexOfQuoteId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpSnapshotData;
            _tmpSnapshotData = _cursor.getString(_cursorIndexOfSnapshotData);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpCreatedBy;
            _tmpCreatedBy = _cursor.getString(_cursorIndexOfCreatedBy);
            _result = new QuoteSnapshot(_tmpId,_tmpQuoteId,_tmpVersionNumber,_tmpSnapshotData,_tmpCreatedAt,_tmpCreatedBy);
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
  public Object getLatestSnapshotVersionNumber(final String quoteId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT MAX(versionNumber) FROM quote_snapshots WHERE quoteId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, quoteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
