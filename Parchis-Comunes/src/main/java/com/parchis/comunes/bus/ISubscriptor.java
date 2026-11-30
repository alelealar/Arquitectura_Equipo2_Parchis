package com.parchis.comunes.bus;

import com.parchis.comunes.eventos.EventoBase;
@FunctionalInterface
public interface ISubscriptor { void onEvent(EventoBase evento); }
