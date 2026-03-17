/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
15.04.2016	w5277c@gmail.com		Начало
13.05.2016	w5277c@gmail.com		Скопировано с основной библиотеки
21.05.2016	w5277c@gmail.com		Переделано для работы с потоком
31.07.2016	w5277c@gmail.com		Поддержка кодировки
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class JNumber extends JObject {
	JNumber(String id) {
		super(id);
	}

	public JNumber(String _id, Object _value) {
		super(_id);
		this.value = null == _value ? "null" : _value.toString();
	}
	public JNumber(String _id, Long _value) {
		super(_id);
		this.value = null == _value ? "null" : Long.toString(_value);
	}
	public JNumber(String _id, Integer _value) {
		super(_id);
		this.value = null == _value ? "null" : Integer.toString(_value);
	}
	public JNumber(String _id, Byte _value) {
		super(_id);
		this.value = null == _value ? "null" : Byte.toString(_value);
	}
	public JNumber(String _id, Double _value) {
		this(_id, _value, null);
	}
	public JNumber(String _id, Double _value, Integer _scale) {
		super(_id);
		if(null == _value) {
			this.value = "null";
		}
		else {
			if(null == _scale) {
				this.value = Double.toString(_value);
			}
			else {
				this.value = new BigDecimal(_value).setScale(_scale, RoundingMode.HALF_UP).toString();
			}
		}
	}

	public char parse(Reader _reader, char _c) throws Exception {
		StringBuilder sb = new StringBuilder();
		sb.append(_c);
		char ch = read(_reader, sb, COMMA, SPACE, CLOSE_BRACKET, SQ_CLOSE_BRACKET, '\r', '\n', '\t'); //todo use isNumber
		try {
			if("null".equals(sb.toString())) {
				value = "null";
			}
			else {
				Double.valueOf(sb.toString());
				value = sb.toString();
			}
		}
		catch(NumberFormatException ex) {
			throw new ParseException("Incorrect value:" + sb.toString());
		}
		return ch;
	}

	@Override
	void writePrefix(OutputStream _os) throws IOException {
		if(null != id) {
			_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER).getBytes("UTF-8"));
		}
	}

	@Override
	void writePostfix(OutputStream _os) throws IOException {
	}

	public int getInt() {
		return "null".equals(value) ? null : Integer.parseInt(value);
	}

	public long getLong() {
		return "null".equals(value) ? null : Long.parseLong(value);
	}

	public void setValue(Long _value) {
		this.value = null == _value ? null : Long.toString(_value);
	}

	public void setValue(Double _value) {
		this.value = null == _value ? null : Double.toString(_value);
	}
}
