package com.dienxoaychieu.chat.shared.web.interfaces;

public interface IRestore<T, R> {
    T restore(R request);
}
