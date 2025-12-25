/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
15.04.2016	w5277c@gmail.com		Начало
13.05.2016	w5277c@gmail.com		Скопировано с основной библиотеки
21.05.2016	w5277c@gmail.com		Переделано для работы с потоком
31.07.2016	w5277c@gmail.com		Поддержка кодировки
14.05.2018	w5277c@gmail.com		Пропущены кавычки для режима без имени
27.03.2019	w5277c@gmail.com		Потоковая запись
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;

public class JString extends JObject {
	JString(String id) {
		super(id);
	}
	public JString(String _id, String _value) {
		super(_id);
		this.value = _value;
	}

	@Override
	public String toString(String _value) {
		return (null == id ? QUOT_MARK + _value + QUOT_MARK : QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER + QUOT_MARK + escape(_value) + QUOT_MARK);
	}

	@Override
	void writePrefix(OutputStream _os) throws IOException {
		if(null == id) {
			_os.write(QUOT_MARK);
		}
		else {
			_os.write((QUOT_MARK + escape(id) + QUOT_MARK + DELIMETER + QUOT_MARK).getBytes("UTF-8"));
		}
	}
	@Override
	void writePostfix(OutputStream _os) throws IOException {
		_os.write(QUOT_MARK);
	}

	@Override
	public void parse(Reader _reader) throws Exception {
		StringBuilder sb = new StringBuilder();
		while(true) {
			readStr(_reader, sb);
			if(sb.length()<0x02) {
				break;
			}
			if(!sb.substring(sb.length()-0x01, sb.length()).equals("\\")) {
				break;
			}
		}
		value = sb.toString();
	}
}
