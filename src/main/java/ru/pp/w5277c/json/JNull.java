/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
06.12.2026	w5277c@gmail.com		Начало
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;
import static ru.pp.w5277c.json.JObject.DELIMETER;
import static ru.pp.w5277c.json.JObject.QUOT_MARK;

public class JNull extends JObject {
	public JNull(String id) {
		super(id);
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
		_os.write("null".getBytes("UTF-8"));
		writePostfix(_os);
	}

	@Override
	void writePostfix(OutputStream _os) throws IOException {
	}
}
