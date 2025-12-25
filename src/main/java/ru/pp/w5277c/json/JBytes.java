/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
22.05.2016	w5277c@gmail.com		Начало
31.07.2016	w5277c@gmail.com		Поддержка кодировки
27.03.2019	w5277c@gmail.com		Потоковая запись
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;

public class JBytes extends JObject {
	public JBytes(String _id, byte[] _value) {
		super(_id);
		this.value = null == _value ? "null" : Utils.printHexBinary(_value);
	}

	@Override
	public String toString(String _value) {
		return (null == id ? _value : QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER + QUOT_MARK + escape(_value) + QUOT_MARK);
	}

	@Override
	void writePrefix(OutputStream _os) throws IOException {
		if(null != id) {
			_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER + QUOT_MARK).getBytes("UTF-8"));
		}
	}

	@Override
	void writePostfix(OutputStream _os) throws IOException {
		if(null != id) {
			_os.write(QUOT_MARK);
		}
	}

	public void set_value(byte[] _value) {
		this.value = null == _value ? "null" : Utils.printHexBinary(_value);
	}
}
