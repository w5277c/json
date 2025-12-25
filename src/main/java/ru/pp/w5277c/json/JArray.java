/*--------------------------------------------------------------------------------------------------------------------------------------------------------------
Владельцем данного исходного кода является Удовиченко Константин Александрович, емайл:w5277c@gmail.com, по всем правовым вопросам обращайтесь на email.
----------------------------------------------------------------------------------------------------------------------------------------------------------------
15.04.2016	w5277c@gmail.com		Начало
14.05.2018	w5277c@gmail.com		Разве у элементов массива могут быть имена?...
27.03.2019	w5277c@gmail.com		Потоковая запись
--------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package ru.pp.w5277c.json;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;

public class JArray extends JObject {
	public JArray() {
		super();
	}
	public JArray(String _id) {
		super(_id);
	}

	@Override
	protected void parse(Reader _reader) throws Exception {
		while(true) {
			char c = skip(_reader, SPACE, TAB, '\r', '\n');

			JObject jobj = null;
			switch(c) {
				case CLOSE_BRACKET:
				case SQ_CLOSE_BRACKET:
					break;
				case OPEN_BRACKET:
					jobj = new JObject();
					((JObject)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case SQ_OPEN_BRACKET:
					jobj = new JArray((String)null);
					((JArray)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case QUOT_MARK:
					jobj = new JString((String)null);
					((JString)jobj).parse(_reader);
					c = (char)_reader.read();
					if(65535 == c) {
						throw new UnexpectedEndException();
					}
					break;
				case T:
				case F:
					jobj = new JBoolean((String)null);
					c = ((JBoolean)jobj).parse(_reader, c);
					break;
				default:
					jobj = new JNumber((String)null);
					c = ((JNumber)jobj).parse(_reader, c);
					break;
			}
			if(null != jobj) {
				jItems.add(jobj);
			}

			if(c == SPACE || c == TAB || c == '\r' || c == '\n') {
				c = skip(_reader, SPACE, TAB, '\r', '\n');
			}

			if(this instanceof JArray && SQ_CLOSE_BRACKET == c) {
				break;
			}
			if(this instanceof JObject && CLOSE_BRACKET == c) {
				break;
			}
			if(COMMA != c) {
				throw new ParseException("Expected comma, got:" + c);
			}
		}
	}

	@Override
	public void write(OutputStream _os) throws IOException {
		super.writePrefix(_os);
		_os.write(SQ_OPEN_BRACKET);
		if(!jItems.isEmpty()) {
			for(JObject jobj : jItems) {
				jobj.write(_os);
				if(jItems.getLast() != jobj) {
					_os.write(COMMA);
				}
			}
		}
		_os.write(SQ_CLOSE_BRACKET);
		super.writePostfix(_os);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(SQ_OPEN_BRACKET);
		if(!jItems.isEmpty()) {
			for(JObject jobj : jItems) {
				sb.append(jobj.toString());
				sb.append(COMMA);
			}
			sb.deleteCharAt(sb.length() - 0x01);
		}
		sb.append(SQ_CLOSE_BRACKET);
		return super.toString(sb.toString());
	}
}
