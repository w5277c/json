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
import static ru.pp.w5277c.json.JObject.DELIMETER;
import static ru.pp.w5277c.json.JObject.QUOT_MARK;

public class JBoolean extends JObject {
	JBoolean(String id) {
		super(id);
	}

	public JBoolean(String _id, boolean _isTrue) {
		super(_id);
		value = _isTrue ? TRUE : FALSE;
	}

	public char parse(Reader _reader, char _c) throws Exception {
		StringBuilder sb = new StringBuilder();
		sb.append(_c);
		char c = read(_reader, sb, COMMA, SPACE, CLOSE_BRACKET, SQ_CLOSE_BRACKET, '\r', '\n', '\t'); //todo use isAlpha
		if(sb.toString().toLowerCase().equals(TRUE) || sb.toString().toLowerCase().equals(FALSE)) {
			value = sb.toString().toLowerCase();
		}
		else {
			throw new ParseException("Incorrect value:" + sb.toString());
		}
		return c;
	}
	
	@Override
	void writePrefix(OutputStream _os) throws IOException {
		if(null!=id) {
			_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER).getBytes("UTF-8"));
		}
	}

	@Override
	public void write(OutputStream _os) throws IOException {
		writePrefix(_os);
		_os.write(escape(value).getBytes("UTF-8"));
		writePostfix(_os);
	}

	@Override
	void writePostfix(OutputStream _os) throws IOException {
	}
}
