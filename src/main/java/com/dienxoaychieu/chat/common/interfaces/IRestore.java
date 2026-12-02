package com.dienxoaychieu.chat.common.interfaces;

public interface IRestore<T, R> {
    T restore(R request);
}
