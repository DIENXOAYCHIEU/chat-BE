package com.dienxoaychieu.chat.core.interfaces;

public interface IRestore<T, R> {
    T restore(R request);
}
