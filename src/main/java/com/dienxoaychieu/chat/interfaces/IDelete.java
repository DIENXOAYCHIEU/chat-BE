package com.dienxoaychieu.chat.interfaces;

public interface IDelete<T, R> {
    T delete(R request);
    T restore(R request);
}
