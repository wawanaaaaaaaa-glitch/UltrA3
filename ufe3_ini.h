#pragma once
#include <string>
#include <fstream>
#include <unordered_map>
namespace ufe3 { inline std::unordered_map<std::string,std::string> ReadIni(const std::string& path){std::unordered_map<std::string,std::string> m;std::ifstream f(path);std::string line;while(std::getline(f,line)){auto p=line.find('=');if(p!=std::string::npos)m[line.substr(0,p)]=line.substr(p+1);}return m;} }
